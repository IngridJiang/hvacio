package tools.vitruv.methodologisttemplate.vsum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class provides tests for VSUM functionality.
 */
public class VSUMExampleTest {

    @Test
    void testInsertFireDamperWithValidPosition(@TempDir Path tempDir) {
        tools.vitruv.methodologisttemplate.vsum.Test test = new tools.vitruv.methodologisttemplate.vsum.Test();

        // Test with valid position within room bounds
        assertDoesNotThrow(() -> {
            test.insertFireDamperWithPositionThenDefineSizes(
                    tempDir,
                    100, 100, 100,  // room dimensions (width, height, length)
                    10, 10, 50,     // duct dimensions
                    50, 50, 0,      // duct position
                    50, 50, 25      // fire damper position (center of room)
            );
        });
    }

    @Test
    void testInsertFireDamperAtBoundaryPosition(@TempDir Path tempDir) {
        tools.vitruv.methodologisttemplate.vsum.Test test = new tools.vitruv.methodologisttemplate.vsum.Test();

        // Test with position at room boundary
        assertDoesNotThrow(() -> {
            test.insertFireDamperWithPositionThenDefineSizes(
                    tempDir,
                    100, 100, 100,  // room dimensions
                    10, 10, 50,     // duct dimensions
                    0, 0, 0,        // duct position at origin
                    0, 0, 0         // fire damper at corner
            );
        });
    }

    @Test
    void testInsertFireDamperWithLargeRoom(@TempDir Path tempDir) {
        tools.vitruv.methodologisttemplate.vsum.Test test = new tools.vitruv.methodologisttemplate.vsum.Test();

        // Test with larger room dimensions
        assertDoesNotThrow(() -> {
            test.insertFireDamperWithPositionThenDefineSizes(
                    tempDir,
                    500, 300, 1000, // large room
                    20, 20, 100,    // larger duct
                    250, 150, 0,    // duct in center
                    250, 150, 500   // fire damper in center
            );
        });
    }

    @Test
    void testPositionExceedsRoomBounds(@TempDir Path tempDir) {
        tools.vitruv.methodologisttemplate.vsum.Test test = new tools.vitruv.methodologisttemplate.vsum.Test();

        // Position exceeds room dimensions (x=200 > width=100)
        // Current behavior: only prints warning, does not throw exception
        assertDoesNotThrow(() -> {
            test.insertFireDamperWithPositionThenDefineSizes(
                    tempDir,
                    100, 100, 100,  // room dimensions
                    10, 10, 50,     // duct dimensions
                    50, 50, 0,      // duct position
                    200, 150, 200   // position OUT OF BOUNDS (exceeds all dimensions)
            );
        });
    }

    @Test
    void testNegativePosition(@TempDir Path tempDir) {
        tools.vitruv.methodologisttemplate.vsum.Test test = new tools.vitruv.methodologisttemplate.vsum.Test();

        // Negative positions
        // Current behavior: only prints warning, does not throw exception
        assertDoesNotThrow(() -> {
            test.insertFireDamperWithPositionThenDefineSizes(
                    tempDir,
                    100, 100, 100,  // room dimensions
                    10, 10, 50,     // duct dimensions
                    50, 50, 0,      // duct position
                    -10, -20, -30   // NEGATIVE position
            );
        });
    }
}
