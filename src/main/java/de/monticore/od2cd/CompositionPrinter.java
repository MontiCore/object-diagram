/* (c) https://github.com/MontiCore/monticore */
package de.monticore.od2cd;

import de.monticore.od4development.OD4DevelopmentMill;
import de.monticore.od4development._symboltable.IOD4DevelopmentArtifactScope;
import de.monticore.od4development._symboltable.IOD4DevelopmentGlobalScope;
import de.monticore.types.mcbasictypes._ast.ASTMCType;

public class CompositionPrinter {
  
  public String create(ASTMCType type) {
    
    String res = "example.Mill." + type.printType().toLowerCase() + "Builder()";
    
    IOD4DevelopmentGlobalScope gs = OD4DevelopmentMill.globalScope();

    // todo (NJ?): unexplained odd distinction, perhaps special case of testing specialities? (randomdly found in MC weekly)
    // -> perhaps add comment
    if (!gs.getSubScopes().isEmpty()) {
      IOD4DevelopmentArtifactScope as = (IOD4DevelopmentArtifactScope) gs.getSubScopes().getFirst();
      
      if (as.getTypeSymbols().containsKey(type.printType()) ||
          as.getOOTypeSymbols().containsKey(type.printType()) ||
          as.getUnknownSymbols().containsKey(type.printType())) {
        res = as.getFullName().toLowerCase() + ".";
        res += as.getFullName() + "Manager.";
        res += type.printType().substring(0,1).toLowerCase() + type.printType().substring(1) + "Builder()";
      }
      
    }
    
    return res;
  }
  
  public String read() {
    return "// NA";
  }
  
  public String write(String type) {
    IOD4DevelopmentGlobalScope gs = OD4DevelopmentMill.globalScope();
    
    if (!gs.getSubScopes().isEmpty()) {
      return ".build().get()";
    }
    return ".build()";
  }
  
  public String update(String attribute, String value) {
    IOD4DevelopmentGlobalScope gs = OD4DevelopmentMill.globalScope();
    
    if (!gs.getSubScopes().isEmpty()) {
      String asName = gs.getSubScopes().getFirst().getName();
      
      String res = "";
      String line = "";
      if (attribute.equals("password")) {
        value = "org.springframework.security.crypto.factory.PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(" + value + ")";
        line = "\n  .registrationDate(java.time.LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS))";
      } else if (value.startsWith(asName)) {
        value = asName.toLowerCase() + "." + value;
      }
      
      return "." + attribute + "(" + value + ")" + line;
    }
    
    return ".set" + attribute.substring(0,1).toUpperCase() + attribute.substring(1) + "(" + value + ")";
  }
  
  public String genType(ASTMCType type) {
    IOD4DevelopmentGlobalScope gs = OD4DevelopmentMill.globalScope();
    String genType = OD4DevelopmentMill.prettyPrint(type, false);
    if (!gs.getSubScopes().isEmpty()) {
      return genType + "Builder";
    } else {
      return genType;
    }
  
  }

}
