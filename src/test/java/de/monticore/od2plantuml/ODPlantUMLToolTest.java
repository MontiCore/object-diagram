package de.monticore.od2plantuml;

import de.monticore.ODTestBasis;
import de.se_rwth.commons.logging.RichConsoleLogHook;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ODPlantUMLToolTest extends ODTestBasis {
  
  private final Path INPUT_OD = PATH.resolve(Paths.get("examples", "od2cd", "Example.od"));
  private final Path INPUT_PATH_DIR = PATH.resolve(Paths.get("symboltable", "tooltest"));
  
  @Test
  void testHelp() {
    String[] args = new String[] { "-h" };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(11, out.size(), String.join("\n", out));
    assertEquals(" usage:  ODPlantUMLTool [-h] [-i <file>] [-path <dirlist>] [-pp <file>]",
        out.getFirst());
  }
  
  @Test
  void testMissingInputPrintsHelp() {
    String[] args = new String[] {};
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(11, out.size(), String.join("\n", out));
    assertEquals(" usage:  ODPlantUMLTool [-h] [-i <file>] [-path <dirlist>] [-pp <file>]",
        out.getFirst());
  }
  
  @Test
  void testPrettyPrintToStdout() {
    String[] args =
        new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString(), "-pp" };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(11, out.size(), String.join("\n", out));
    assertEquals("@startuml", out.getFirst());
    assertEquals("note \"OD\" as tag #white", out.get(1));
    assertEquals("@enduml", out.getLast());
  }
  
  /** OD4Report models, e.g., with dates, are supported, too. */
  @Test
  void testPrettyPrintOD4ReportModel() {
    Path input = PATH.resolve(Paths.get("examples", "od2cd", "MyFamily.od"));
    String[] args = new String[] { "-i", input.toString(), "-path", PATH.toString(), "-pp" };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);

    assertEquals("@startuml", out.getFirst(), String.join("\n", out));
    assertTrue(out.contains("  bought = 2020-01-05 15:30:00"), String.join("\n", out));
    assertEquals("@enduml", out.getLast());
  }

  @Test
  @Disabled("Disabled because PlantUML currently requires local GraphViz installation on Linux")
  void testPrettyPrintToPngFile() {
    Path output = getTmpFilePath("diagram.png");
    
    String[] args =
        new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString(), "-pp",
            output.toString() };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(1, out.size(), String.join("\n", out));
    assertEquals(ODPlantUMLTool.SUCCESS_IMAGE_GENERATED.formatted(output.toString()), out.getFirst());

    assertTrue(Files.exists(output));
  }
  
  @Test
  void testPrettyPrintWithUnsupportedFormat() {
    Path output = getTmpFilePath("diagram.xyz");
    
    String[] args =
        new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString(), "-pp",
            output.toString() };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(1, out.size(), String.join("\n", out));
    assertEquals(getAsError(ODPlantUMLTool.ERROR_UNSUPPORTED_FORMAT, "xyz"), out.getFirst());
    
    assertFalse(Files.exists(output));
  }
  
  @Test
  void testPrettyPrintWithMissingExtension() {
    Path output = getTmpFilePath("diagram");
    
    String[] args =
        new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString(), "-pp",
            output.toString() };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(1, out.size(), String.join("\n", out));
    assertEquals(getAsError(ODPlantUMLTool.ERROR_MISSING_EXTENSION), out.getFirst());
    assertFalse(Files.exists(output));
  }
  
  @Test
  @Disabled("Disabled because PlantUML currently requires local GraphViz installation on Linux")
  void testPrettyPrintToSvgFile() {
    Path output = getTmpFilePath("diagram.svg");
    
    String[] args =
        new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString(), "-pp",
            output.toString() };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(1, out.size(), String.join("\n", out));
    assertEquals(ODPlantUMLTool.SUCCESS_IMAGE_GENERATED.formatted(output.toString()), out.getFirst());
    assertTrue(Files.exists(output));
  }
  
  @Test
  void testParseOnlyWithoutPrettyPrint() {
    String[] args = new String[] { "-i", INPUT_OD.toString(), "-path", INPUT_PATH_DIR.toString() };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    // no output expected: no -pp given
    assertEquals(0, out.size());
  }
  
  @Test
  void testNonExistentInputFile() {
    String[] args =
        new String[] { "-i", "nonexistent/does_not_exist.od", "-path", INPUT_PATH_DIR.toString(),
            "-pp" };
    List<String> out = ODPlantUMLTestUtil.runToolInSeparateProcess(args);
    
    assertEquals(1, out.size());
    assertTrue(out.getFirst().matches(".*0xA0114x\\d{5} IOException occurred for file "
        + "nonexistent/does_not_exist.od"), out.getFirst());
  }
  
  protected String getAsError(String base, String... data) {
    return RichConsoleLogHook.RED_BOLD + "[ERROR]" + RichConsoleLogHook.RESET + "  " + base.formatted(data).strip();
  }
}
