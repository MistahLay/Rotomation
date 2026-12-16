package board;

import com.lay.rotomation.api.upgrades.*;
import com.lay.rotomation.api.upgrades.managers.UpgradeChipManager;
import org.junit.jupiter.api.Test;

import java.util.Objects;

public class BoardTest {

    @Test
    public void boardTest() {
//        UpgradeChip squareBlock = UpgradeChip.Builder.create(
//                "squareblock",
//                "OX",
//                "AX"
//        ).build();
//
//        UpgradeChip lBlock = UpgradeChip.Builder.create(
//                "lblock",
//                " X",
//                " X",
//                "XO"
//        ).addPredicate('O', (x, y, board) -> {
//            UpgradeChip.ChipPart rightPart = board.getPartAt(x + 1, y);// Right Part
//            String id = rightPart.id();
//            return Objects.equals(id, "squareblock#A") ? UpgradeBoost.ModificationType.ADDITIVE.createHolder(MachineUpgrade.SPEED, 2) : null;
//        })
//                .build();
//        UpgradeCircuit circuit = new UpgradeCircuit(10, 10, "machine_circuit");
//
//        UpgradeCircuit.CircuitBoard board = circuit.createBoard();
//
//        board.placeChip(lBlock, 2,4);
//        board.placeChip(squareBlock, 0, 2);
//        board.placeChip(squareBlock, 3, 3);
//
//        for (UpgradeChip.ChipPart[] partY : board.getAllParts()) {
//            for (UpgradeChip.ChipPart part : partY) {
//                System.out.print(part == null ? "*" : part.getCharacter());;
//            }
//            System.out.print("\n");
//        }
//
//        board.applyBoosts();
//
//        System.out.println(board.getUpgrades());

    }

}
