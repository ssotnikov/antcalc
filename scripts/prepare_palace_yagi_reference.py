"""Generate a Palace FEM case for the existing 145 MHz dipole or Yagi check."""

import argparse
import json
import math
from pathlib import Path

import gmsh

from verify_nec_split_feed import MODELS, RADIUS_M
from verify_yagi_gap_segments import FREQUENCIES


def prepare_mesh(model, gap, sphere_radius, port_size, mesh_path):
    gmsh.initialize()
    try:
        gmsh.option.setNumber("General.Verbosity", 2)
        gmsh.option.setNumber("General.NumThreads", 2)
        gmsh.model.add(model)
        occ = gmsh.model.occ
        source, elements = MODELS[model]
        feed_x = elements[source].x
        sphere = occ.addSphere(feed_x, 0, 0, sphere_radius)
        conductors = []
        for index, element in enumerate(elements):
            half = element.span / 2
            intervals = ((-half, -gap / 2), (gap / 2, half)) if index == source else ((-half, half),)
            for start, end in intervals:
                tube = occ.addCylinder(element.x, 0, start, 0, 0, end - start, RADIUS_M)
                conductors.append((3, tube))
        strip = occ.addRectangle(feed_x - RADIUS_M, -gap / 2, 0, 2 * RADIUS_M, gap)
        occ.rotate([(2, strip)], feed_x, 0, 0, 1, 0, 0, math.pi / 2)
        _, [sphere_parts, *conductor_parts, strip_parts] = occ.fragment(
            [(3, sphere)], [*conductors, (2, strip)]
        )
        occ.synchronize()

        metal = {part for parts in conductor_parts for part in parts if part[0] == 3}
        air = set(sphere_parts) - metal
        metal_faces = gmsh.model.getBoundary(sorted(metal), oriented=False)
        port_faces = [tag for dimension, tag in strip_parts if dimension == 2]
        boundary = gmsh.model.getBoundary(sorted(air), oriented=False)
        outer = set(boundary) - set(metal_faces)
        if len(air) != 1 or len(outer) != 1 or len(port_faces) != 1:
            raise ValueError("Expected one air region, one outer sphere and one port surface")
        port_area = occ.getMass(2, port_faces[0])
        if not math.isclose(port_area, 2 * RADIUS_M * gap, rel_tol=1e-6):
            raise ValueError(f"Unexpected port area: {port_area} m²")
        port_edges = set(gmsh.model.getBoundary([(2, port_faces[0])], oriented=False))
        contacts = port_edges & set(gmsh.model.getBoundary(metal_faces, combined=False, oriented=False))
        if len(contacts) != 2:
            raise ValueError("The port must contact both driven arms along their terminal edges")

        # Keep the conductor boundaries as PEC. Their interiors are outside the FEM domain.
        occ.remove(sorted(metal), recursive=False)
        occ.synchronize()
        gmsh.model.addPhysicalGroup(2, [tag for _, tag in metal_faces], 1, "PEC")
        gmsh.model.addPhysicalGroup(2, port_faces, 3, "Port")
        gmsh.model.addPhysicalGroup(2, [tag for _, tag in outer], 4, "Absorbing")
        gmsh.model.addPhysicalGroup(3, [tag for _, tag in air], 7, "Air")

        field = gmsh.model.mesh.field
        port_distance = field.add("Distance")
        field.setNumbers(port_distance, "SurfacesList", port_faces)
        port_refinement = field.add("Threshold")
        field.setNumber(port_refinement, "InField", port_distance)
        field.setNumber(port_refinement, "SizeMin", port_size)
        field.setNumber(port_refinement, "SizeMax", 0.20)
        field.setNumber(port_refinement, "DistMin", gap / 4)
        field.setNumber(port_refinement, "DistMax", 0.30)
        wires = field.add("Distance")
        field.setNumbers(wires, "SurfacesList", [tag for _, tag in metal_faces])
        wire_refinement = field.add("Threshold")
        field.setNumber(wire_refinement, "InField", wires)
        field.setNumber(wire_refinement, "SizeMin", RADIUS_M / 2)
        field.setNumber(wire_refinement, "SizeMax", 0.20)
        field.setNumber(wire_refinement, "DistMin", RADIUS_M)
        field.setNumber(wire_refinement, "DistMax", 0.30)
        refinement = field.add("Min")
        field.setNumbers(refinement, "FieldsList", [port_refinement, wire_refinement])
        field.setAsBackgroundMesh(refinement)
        gmsh.option.setNumber("Mesh.MeshSizeFromPoints", 0)
        gmsh.option.setNumber("Mesh.MeshSizeMin", port_size / 2)
        gmsh.option.setNumber("Mesh.MeshSizeMax", 0.20)
        gmsh.option.setNumber("Mesh.MeshSizeFromCurvature", 16)
        gmsh.option.setNumber("Mesh.MeshSizeExtendFromBoundary", 0)
        gmsh.option.setNumber("Mesh.MshFileVersion", 2.2)
        gmsh.option.setNumber("Mesh.Binary", 1)
        gmsh.option.setNumber("Mesh.Algorithm3D", 10)
        gmsh.model.mesh.generate(3)
        _, element_groups, _ = gmsh.model.mesh.getElements(3, next(iter(air))[1])
        air_tetrahedra = [tag for group in element_groups for tag in group]
        if not air_tetrahedra:
            raise ValueError("The mesh contains no air elements")
        quality = gmsh.model.mesh.getElementQualities(air_tetrahedra, "minSJ")
        if min(quality) <= 0:
            raise ValueError("The air mesh contains an inverted or degenerate element")
        gmsh.write(str(mesh_path))
        return len(air_tetrahedra)
    finally:
        gmsh.finalize()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", choices=MODELS, required=True)
    parser.add_argument("--gap-mm", type=int, choices=(20, 40), required=True)
    parser.add_argument("--port-cell-mm", type=float, choices=(1, 2), default=2)
    parser.add_argument("--sphere-m", type=float, choices=(3, 4), default=3)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    count = prepare_mesh(args.model, args.gap_mm / 1000, args.sphere_m,
                         args.port_cell_mm / 1000, args.output / "model.msh")
    config = {
        "Problem": {"Type": "Driven", "Output": "postpro"},
        "Model": {"Mesh": "model.msh", "L0": 1.0},
        "Domains": {"Materials": [{"Attributes": [7]}]},
        "Boundaries": {
            "PEC": {"Attributes": [1]},
            "Absorbing": {"Attributes": [4]},
            "LumpedPort": [{"Index": 1, "R": 50.0, "Excitation": True,
                            "Attributes": [3], "Direction": "+Z"}],
        },
        "Solver": {
            "Order": 2,
            "Driven": {"Samples": [{"Type": "Point", "Freq": [f / 1000 for f in FREQUENCIES]}]},
            "Linear": {"KSPType": "GMRES", "Tol": 1e-8, "MaxIts": 300},
        },
    }
    (args.output / "model.json").write_text(json.dumps(config, indent=2) + "\n", encoding="utf-8")
    print(f"{args.model}: {count} air tetrahedra, gap {args.gap_mm} mm, port cells {args.port_cell_mm:g} mm")


if __name__ == "__main__":
    main()
