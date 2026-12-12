package local.antenna.calculator.measurements

import java.io.DataOutputStream
import java.io.File
import local.antenna.calculator.core.journal.SweepContext
import local.antenna.calculator.core.journal.SweepFeedline
import java.io.IOException
import local.antenna.calculator.core.measurements.Touchstone
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MeasurementStorageTest {
    @get:Rule val temporary = TemporaryFolder()

    private fun trace(name: String = "example.s1p") = MeasurementTrace(
        name, Touchstone.read("# MHz S RI R 50\n145 0.2 0.3\n146 0.1 0".byteInputStream()), SweepPlane.FEED_POINT,
    )

    @Test fun workspaceSurvivesColdStartAndUnknownSchemaIsPreserved() {
        val directory = temporary.newFolder()
        val storage = MeasurementStorage(directory)
        assertEquals(listOf(null, null), storage.readWorkspace())
        storage.writeWorkspace(listOf(trace(), trace("second.s1p")))
        assertEquals(listOf(trace(), trace("second.s1p")), MeasurementStorage(directory).readWorkspace())
        val workspace = File(directory, "workspace.bin")
        val newer = byteArrayOf(0, 0, 0, 2, 42)
        workspace.writeBytes(newer)
        assertThrows(IOException::class.java) { storage.readWorkspace() }
        assertThrows(IOException::class.java) { storage.writeWorkspace(listOf(trace(), null)) }
        assertArrayEquals(newer, workspace.readBytes())
        val damaged = byteArrayOf(0, 0, 0, 1, 1, 42)
        workspace.writeBytes(damaged)
        assertThrows(IOException::class.java) { storage.writeWorkspace(listOf(trace(), null)) }
        assertArrayEquals(damaged, workspace.readBytes())
    }

    @Test fun attachmentsDeduplicateAndRetainReferencedFiles() {
        val directory = temporary.newFolder()
        val first = trace()
        val storage = MeasurementStorage(directory)
        val ref = storage.addAttachments(listOf(first, first), emptySet()).singleDistinct()
        assertEquals(first, MeasurementStorage(directory).readAttachment(ref))
        val another = storage.addAttachments(listOf(trace("another.s1p")), setOf(ref.id)).single()
        assertNotNull(storage.readAttachment(ref))
        assertNotNull(storage.readAttachment(another))
        storage.addAttachments(listOf(trace("third.s1p")), setOf(another.id))
        assertNull(storage.readAttachment(ref))
    }

    @Test fun workspaceReadsSchemaOneAndPreservesIndependentContexts() {
        val directory = temporary.newFolder()
        val storage = MeasurementStorage(directory)
        val first = trace()
        val old = storage.addAttachments(listOf(first), emptySet()).single()
        val attachment = File(directory, "attachments/" + old.id + ".bin").readBytes()
        DataOutputStream(File(directory, "workspace.bin").outputStream()).use {
            it.writeInt(1)
            it.writeBoolean(true)
            it.write(attachment, 4, attachment.size - 4)
            it.writeBoolean(false)
        }
        assertEquals(listOf(first, null), storage.readWorkspace())

        val direct = first.copy(context = SweepContext(feedline = SweepFeedline.DIRECT))
        val cable = first.copy(context = SweepContext(SweepFeedline.CABLE, "RG-58", 10.0, 0.66))
        storage.writeWorkspace(listOf(direct, cable))
        assertEquals(listOf(direct, cable), storage.readWorkspace())
        val refs = storage.addAttachments(listOf(direct, cable), setOf(old.id))
        assertEquals(listOf(old.id, old.id), refs.map { it.id })
        assertEquals(direct, storage.readAttachment(refs[0]))
        assertEquals(cable, storage.readAttachment(refs[1]))
        assertEquals(first, storage.readAttachment(old))
    }

    @Test fun attachmentBudgetRejectsOversizedWrite() {
        val directory = temporary.newFolder()
        val attachments = File(directory, "attachments").apply { mkdir() }
        val id = "a".repeat(64)
        val blob = File(attachments, "$id.bin")
        java.io.RandomAccessFile(blob, "rw").use { it.setLength(20L * 1024 * 1024) }
        assertThrows(AttachmentLimitException::class.java) {
            MeasurementStorage(directory).addAttachments(listOf(trace()), setOf(id))
        }
        assertArrayEquals(arrayOf("$id.bin"), attachments.list())
    }

    private fun <T> List<T>.singleDistinct(): T {
        assertEquals(2, size)
        return distinct().single()
    }
}
