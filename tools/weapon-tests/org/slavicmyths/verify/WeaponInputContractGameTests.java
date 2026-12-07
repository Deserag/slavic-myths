package org.slavicmyths.verify;

import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("slavicmyths_weapon_architecture") @PrefixGameTestTemplate(false)
public final class WeaponInputContractGameTests {
 @GameTest(template="empty") public static void allWeaponFourInputCombinations(GameTestHelper t) {
  try(var stream=WeaponInputContractGameTests.class.getResourceAsStream("/weapon-input-baseline.json")) {
   t.assertTrue(stream!=null,"Missing original input baseline");
   var expected=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
   var ids=new java.util.ArrayList<String>();for(var row:expected)ids.add(row.getAsJsonObject().get("id").getAsString());
   t.assertTrue(ids.size()==172,"Input baseline must cover entire catalogue");
   var actual=WeaponInputSnapshot.capture(ids);
   java.nio.file.Files.writeString(java.nio.file.Path.of("weapon-input-contract.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(actual));
   for(int i=0;i<expected.size();i++)t.assertTrue(expected.get(i).equals(actual.get(i)),"Weapon input contract changed: expected="+expected.get(i)+" actual="+actual.get(i));
   t.succeed();
  }catch(java.io.IOException failure){throw new RuntimeException(failure);}
 }
}
