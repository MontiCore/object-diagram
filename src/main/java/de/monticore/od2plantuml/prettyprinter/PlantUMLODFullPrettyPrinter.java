package de.monticore.od2plantuml.prettyprinter;

import de.monticore.dateliterals._prettyprint.DateLiteralsPrettyPrinter;
import de.monticore.expressions.commonexpressions._ast.ASTQualifiedNameExpression;
import de.monticore.expressions.commonexpressions._prettyprint.CommonExpressionsPrettyPrinter;
import de.monticore.expressions.expressionsbasis._prettyprint.ExpressionsBasisPrettyPrinter;
import de.monticore.literals.mccommonliterals._prettyprint.MCCommonLiteralsPrettyPrinter;
import de.monticore.od4report.OD4ReportMill;
import de.monticore.od4report._visitor.OD4ReportTraverser;
import de.monticore.odbasis._ast.ASTODArtifact;
import de.monticore.prettyprint.IndentPrinter;

/**
 * Base class initializing the individual pretty printers. Must override the visitors, handlers for
 * each individual pretty printer
 */
public class PlantUMLODFullPrettyPrinter {
  
  protected OD4ReportTraverser traverser;
  protected IndentPrinter printer;
  
  public PlantUMLODFullPrettyPrinter() {
    printer = new IndentPrinter();
    traverser = OD4ReportMill.traverser();
    MCCommonLiteralsPrettyPrinter literalsPrettyPrinter =
        new MCCommonLiteralsPrettyPrinter(printer, false);
    traverser.add4MCCommonLiterals(literalsPrettyPrinter);
    traverser.setMCCommonLiteralsHandler(literalsPrettyPrinter);
    ExpressionsBasisPrettyPrinter expressionsBasisPrettyPrinter =
        new ExpressionsBasisPrettyPrinter(printer, false);
    traverser.add4ExpressionsBasis(expressionsBasisPrettyPrinter);
    traverser.setExpressionsBasisHandler(expressionsBasisPrettyPrinter);
    // lists and maps as attribute values, printed in OD syntax
    PlantUMLODAttributePrettyPrinter odAttributePrettyPrinter =
        new PlantUMLODAttributePrettyPrinter(printer);
    traverser.setODAttributeHandler(odAttributePrettyPrinter);
    CommonExpressionsPrettyPrinter commonExpressionsPrettyPrinter =
        new CommonExpressionsPrettyPrinter(printer, false) {
          // no MCBasicTypes printer is added, as object types are printed separately
          @Override
          public void handle(ASTQualifiedNameExpression node) {
            getPrinter().print(node.getMCQualifiedName().getQName());
          }
        };
    traverser.add4CommonExpressions(commonExpressionsPrettyPrinter);
    traverser.setCommonExpressionsHandler(commonExpressionsPrettyPrinter);
    DateLiteralsPrettyPrinter dateLiteralsPrettyPrinter =
        new DateLiteralsPrettyPrinter(printer, false);
    traverser.add4DateLiterals(dateLiteralsPrettyPrinter);
    traverser.setDateLiteralsHandler(dateLiteralsPrettyPrinter);
    PlantUMLODBasisPrettyPrinter plantUmlOdBasisPrettyPrinter =
        new PlantUMLODBasisPrettyPrinter(printer);
    traverser.add4ODBasis(plantUmlOdBasisPrettyPrinter);
    traverser.setODBasisHandler(plantUmlOdBasisPrettyPrinter);
    PlantUMLODLinkPrettyPrinter plantUmlOdLinkPrettyPrinter =
        new PlantUMLODLinkPrettyPrinter(printer);
    traverser.add4ODLink(plantUmlOdLinkPrettyPrinter);
    traverser.setODLinkHandler(plantUmlOdLinkPrettyPrinter);
    PlantUMLODReportPrettyPrinter plantUMLODReportPrettyPrinter =
        new PlantUMLODReportPrettyPrinter(printer);
    traverser.add4OD4Report(plantUMLODReportPrettyPrinter);
    traverser.setOD4ReportHandler(plantUMLODReportPrettyPrinter);
  }
  
  /**
   * Pretty print the parsed OD.
   *
   * @param a the parsed OD artifact
   * @return indented pretty printed PlantUML syntax
   */
  public String prettyprint(ASTODArtifact a) {
    a.accept(traverser);
    return printer.getContent();
  }
}