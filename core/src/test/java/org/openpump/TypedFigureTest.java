package org.openpump;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** A figure typed into a box: a comma is a decimal point, and one outside what the box can hold
 *  is said and not turned into the limit. (The box itself letting the comma through is Android's
 *  own code and is not run here; TypedBoxesTest checks every box asks for it.) */
class TypedFigureTest {
    @AfterEach void units() { Model.Fmt.unit = Model.Fmt.U_INHG; Model.Fmt.sizeUnit = "cm"; }

    @Test void aBoxTakesBothSeparatorsAndBothReadTheSame() {
        for (char c : "0123456789.,".toCharArray())
            assertTrue(TypedFigure.DECIMAL_KEYS.indexOf(c) >= 0, "the key " + c);
        Model.Fmt.unit = Model.Fmt.U_INHG;
        assertEquals(29, TypedFigure.typed("8,5", true));
        assertEquals(TypedFigure.typed("8.5", true), TypedFigure.typed("8,5", true));
        Model.Fmt.unit = Model.Fmt.U_KPA;
        assertEquals(28, TypedFigure.typed("28,0", true), "what the app prints, typed back");
    }

    @Test void aPullOverTheLimitIsRefusedNotSetToTheLimit() {
        Model.Fmt.unit = Model.Fmt.U_INHG;
        int typed = TypedFigure.typed("85", true);
        assertEquals("At most −11.8 inHg — nothing changed", TypedFigure.pressure(typed, 0, 40));
        assertEquals("At least −2.1 inHg — nothing changed", TypedFigure.pressure(3, 7, 57));
    }

    @Test void theLimitItselfTypedAsItIsPrintedIsTaken() {
        for (String u : new String[] { Model.Fmt.U_INHG, Model.Fmt.U_KPA, "cmHg" }) {
            Model.Fmt.unit = u;
            for (int k = 1; k <= 57; k++) {
                String shown = Model.Fmt.mag(k).split(" ")[0];
                assertNull(TypedFigure.pressure(TypedFigure.typed(shown, true), 0, k), shown + " " + u);
            }
        }
        Model.Fmt.sizeUnit = "in";
        assertNull(TypedFigure.cm(Model.Fmt.typedCm(11.81), 5.0, 30.0), "30 cm, as inches print it");
        assertNull(TypedFigure.cm(Model.Fmt.typedCm(1.97), 5.0, 30.0));
    }

    @Test void aLengthWithItsPointLostIsRefusedNotStoredAsTheLongest() {
        Model.Fmt.sizeUnit = "cm";
        assertEquals("At most 30.0 cm — nothing changed", TypedFigure.cm(155, 5.0, 30.0));
        assertNull(TypedFigure.cm(15.5, 5.0, 30.0));
    }

    @Test void aFigureTooLongForTheAppStaysTooBig() {
        assertEquals(Integer.MAX_VALUE, TypedFigure.whole(4294967306.0));
        Model.Fmt.unit = Model.Fmt.U_KPA;
        assertEquals(Integer.MAX_VALUE, TypedFigure.typed("4294967306", true), "it read as 10 kPa");
    }

    @Test void theNoteAfterATypedPressureNamesTheFigureThatWasTyped() {
        Model.Fmt.unit = Model.Fmt.U_INHG;
        assertEquals("9.0 is not on the wire — set to 8.9 inHg, the nearest whole kPa",
            Model.Fmt.snapNote(9.0, 30));
        assertNull(Model.Fmt.snapNote(8.0, 27), "8.0 inHg prints back as typed: nothing to say");
        Model.Fmt.unit = Model.Fmt.U_KPA;
        assertNull(Model.Fmt.snapNote(28.0, 28));
    }
}
