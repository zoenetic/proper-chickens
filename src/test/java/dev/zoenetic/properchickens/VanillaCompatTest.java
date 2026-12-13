package dev.zoenetic.properchickens;

//? if >=1.21.5 {
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.animal.chicken.ColdChickenModel;
//?} else {
/*import net.minecraft.client.model.ChickenModel;
 *///?}
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VanillaCompatTest {

    @Test
    void vanillaChickenLoadsOurModel() {
        //? if >=1.21.5 {
            var root = AdultChickenModel.createBodyLayer().bakeRoot();
            assertTrue(root.hasChild("tail"), "Our model has no tail");
            assertDoesNotThrow(() -> new AdultChickenModel(root), "Our model should be created");
        //?} else {
            /*var root = ChickenModel.createBodyLayer().bakeRoot();
            assertTrue(root.hasChild("tail"), "Our model has no tail");
            assertDoesNotThrow(() -> new ChickenModel<>(root), "Our model should be created");
        *///?}
    }

    //? if >=1.21.5 {
    @Test
    void coldLayerBuildsOurVanillaModel() {
        var root = ColdChickenModel.createBodyLayer().bakeRoot();
        assertTrue(root.hasChild("tail"), "Our model has no tail");
        assertDoesNotThrow(() -> new ColdChickenModel(root), "Our model should be created");
    }
    //?}
}
