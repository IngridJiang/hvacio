package tools.vitruv.methodologisttemplate.vsum;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 
 */
public class VSUMRunner {

    public static void main(String[] args) {
      
        Path workDir = Paths.get("galette-output-0");

        System.out.println("Running VSUM in " + workDir.toAbsolutePath());
        new Test().insertFireDamperWithPositionThenDefineSizes(
                workDir,
                100, 100, 100,  // room dimensions
                10, 10, 50,     // duct dimensions
                50, 50, 0,      // duct position
                50, 50, 25);    // fire damper position
    }
}
