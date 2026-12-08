#!/usr/bin/env python3
"""Local AntCalc statistics collector and owner report."""

import argparse
import hashlib
import hmac
import ipaddress
import json
import logging
import socketserver
import sqlite3
from contextlib import closing
from datetime import datetime
from http.server import BaseHTTPRequestHandler
from pathlib import Path
from zoneinfo import ZoneInfo

MOSCOW = ZoneInfo("Europe/Moscow")
ROUTES = {"/__visits/android": "android", "/__visits/handbook": "handbook"}
SITE = "https://antcalc.ssotnikov.pro"


class Statistics:
    def __init__(self, path, key):
        if len(key) != 32:
            raise ValueError("The statistics key must contain exactly 32 random bytes")
        self.path = path
        self.key = key
        fingerprint = hmac.digest(key, b"antcalc/key-verification/v1", "sha256")
        with closing(sqlite3.connect(path)) as db, db:
            db.executescript("""
                CREATE TABLE IF NOT EXISTS metadata (name TEXT PRIMARY KEY, value BLOB NOT NULL);
                CREATE TABLE IF NOT EXISTS android_ips (digest BLOB PRIMARY KEY) WITHOUT ROWID;
                CREATE TABLE IF NOT EXISTS daily (
                    channel TEXT NOT NULL, day TEXT NOT NULL, total INTEGER NOT NULL,
                    PRIMARY KEY (channel, day)
                ) WITHOUT ROWID;
            """)
            db.execute("INSERT OR IGNORE INTO metadata VALUES ('key', ?)", (fingerprint,))
            saved, = db.execute("SELECT value FROM metadata WHERE name = 'key'").fetchone()
            if not hmac.compare_digest(saved, fingerprint):
                raise ValueError("The configured statistics key does not match the database")

    def accept(self, channel, when, connection_ip=None):
        day = when.astimezone(MOSCOW).date().isoformat()
        digest = None
        try:
            address = ipaddress.ip_address(connection_ip)
            if isinstance(address, ipaddress.IPv6Address) and address.ipv4_mapped:
                address = address.ipv4_mapped
            if not address.is_global or address.is_multicast or getattr(address, "scope_id", None):
                raise ValueError("Expected a public IP address")
        except ValueError:
            if channel == "android":
                raise
        else:
            # Keep the existing hash namespace and table to preserve previously counted addresses.
            digest = hmac.digest(self.key, b"antcalc/android-ip/v1\0" + address.packed, "sha256")
        with closing(sqlite3.connect(self.path)) as db, db:
            if digest is not None:
                db.execute("INSERT OR IGNORE INTO android_ips VALUES (?)", (digest,))
                if channel == "handbook":
                    db.execute("""
                        INSERT INTO metadata VALUES ('handbook_ip_first_day', ?)
                        ON CONFLICT (name) DO UPDATE SET value = min(value, excluded.value)
                    """, (day,))
            db.execute("""
                INSERT INTO daily VALUES (?, ?, 1)
                ON CONFLICT (channel, day) DO UPDATE SET total = total + 1
            """, (channel, day))


def report(path):
    with closing(sqlite3.connect(path.resolve().as_uri() + "?mode=ro", uri=True)) as db:
        db.execute("BEGIN")
        unique, = db.execute("SELECT count(*) FROM android_ips").fetchone()
        handbook_ip_start = db.execute(
            "SELECT value FROM metadata WHERE name = 'handbook_ip_first_day'"
        ).fetchone()
        daily = {channel: {} for channel in ROUTES.values()}
        for channel, day, total in db.execute("SELECT channel, day, total FROM daily ORDER BY day"):
            daily[channel][day] = total
    android_first_day = next(iter(daily["android"]), None)
    handbook_ip_first_day = handbook_ip_start[0] if handbook_ip_start else None
    return {
        "timezone": MOSCOW.key,
        "unique_public_ips": unique,
        "unique_ips_first_counted_on": min(
            (day for day in (android_first_day, handbook_ip_first_day) if day is not None), default=None
        ),
        "handbook_ips_first_counted_on": handbook_ip_first_day,
        "android_first_counted_on": android_first_day,
        "handbook_first_counted_on": next(iter(daily["handbook"]), None),
        "android_launches_by_day": daily["android"],
        "handbook_visits_by_day": daily["handbook"],
    }


class VisitHandler(BaseHTTPRequestHandler):
    def log_message(self, *_args):
        # Do not log request headers, paths or originating addresses.
        return

    def do_POST(self):
        channel = ROUTES.get(self.path)
        if channel is None:
            self.reply(404)
            return
        if self.headers.get("Transfer-Encoding") or self.headers.get("Content-Length", "0") != "0":
            self.reply(400)
            return
        if channel == "handbook" and self.headers.get("Origin") != SITE:
            self.reply(403)
            return
        try:
            self.server.statistics.accept(channel, datetime.now(MOSCOW), self.headers.get("X-AntCalc-Connection-IP"))
        except ValueError:
            self.reply(400)
        except sqlite3.Error:
            logging.error("AntCalc statistics storage is unavailable")
            self.reply(503)
        else:
            self.reply(204)

    def reply(self, status):
        self.send_response_only(status)
        self.send_header("Cache-Control", "no-store")
        self.send_header("Content-Length", "0")
        self.end_headers()


class VisitServer(socketserver.UnixStreamServer):
    def get_request(self):
        connection, address = super().get_request()
        connection.settimeout(3)
        return connection, address

    def handle_error(self, request, client_address):
        logging.warning("AntCalc statistics connection closed during request handling")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--db", type=Path, required=True)
    modes = parser.add_subparsers(dest="command", required=True)
    modes.add_parser("report")
    serve = modes.add_parser("serve")
    serve.add_argument("--key", type=Path, required=True)
    serve.add_argument("--socket", type=Path, required=True)
    args = parser.parse_args()
    if args.command == "report":
        print(json.dumps(report(args.db), indent=2))
        return
    statistics = Statistics(args.db, args.key.read_bytes())
    with VisitServer(str(args.socket), VisitHandler) as server:
        server.statistics = statistics
        server.serve_forever()


if __name__ == "__main__":
    main()
