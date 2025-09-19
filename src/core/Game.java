package core;

import java.util.List;

public class Game {
    private Move[] moveHistory;
    private long[] bitboards = new long[15];
    private String outcome = "None";
    private int fullMoves = 0;

    public Game(Move[] moveHistory, long[] bitboards, String outcome) {
        this.moveHistory = moveHistory;
        this.bitboards = bitboards;
        this.outcome = outcome;
    }

    public Game() {
        // Initialize starting game state
        String outcome = "None";

        for (int i = 0; i < 15; i++) {
            bitboards[i] = 0L;
        }

        // Set white and black bitboards to all starting position
        bitboards[0]  = 0x000000000000FF00L; // White pawns
        bitboards[1]  = 0x0000000000000042L; // White knights
        bitboards[2]  = 0x0000000000000024L; // White bishops
        bitboards[3]  = 0x0000000000000081L; // White rooks
        bitboards[4]  = 0x0000000000000008L; // White queen
        bitboards[5]  = 0x0000000000000010L; // White king

        bitboards[6]  = 0x00FF000000000000L; // Black pawns
        bitboards[7]  = 0x4200000000000000L; // Black knights
        bitboards[8]  = 0x2400000000000000L; // Black bishops
        bitboards[9]  = 0x8100000000000000L; // Black rooks
        bitboards[10] = 0x0800000000000000L; // Black queen
        bitboards[11] = 0x1000000000000000L; // Black king
        bitboards[12] = GameLogic.sumBitboards(new long[] { bitboards[0], bitboards[1], bitboards[2],
                bitboards[3], bitboards[4], bitboards[5]}); // White pieces
        bitboards[13] = GameLogic.sumBitboards(new long[] { bitboards[6], bitboards[7], bitboards[8],
                bitboards[9], bitboards[10], bitboards[11]}); // Black pieces
        bitboards[14] = GameLogic.sumBitboards(new long[] { bitboards[12], bitboards[13]}); // All pieces
        addMove("cxe5");
    }

    public void addMove(String token) {
        String substring = token.substring(token.length() - 2); // Last two chars, always the position.
        int toSquare = 0;
        int fromSquare = 0;

        // Ensure substring is in proper form, where first char is alphabetical from a-g
        // and second char is numeric from 1-8
        toSquare = GameLogic.getIntegerPosition(substring);
        fromSquare = findFromSquare(token, toSquare);
        System.out.println("Substring: " + substring);
        System.out.println("Move: "
                + GameLogic.getPositionString(fromSquare) + "/" + GameLogic.getPositionString(toSquare));
    }

    private int findFromSquare(String token, int toSquare) {
        boolean whiteTurn = (fullMoves % 2 == 0);
        int squareChecked = toSquare;
        int pieceType = getPieceType(token); // [0..5], Pawn, Knight, Bishop, Rook, Queen, King

        switch (pieceType) {
            case 0: {
                for (int i = 0; i < 2; i++) {
                    squareChecked = whiteTurn ? squareChecked - 8 : squareChecked + 8;
                }
                if (token.charAt(1) == 'x') {
                    int toFile = toSquare % 8;
                    int fromFile = GameLogic.fileToInteger.get(token.charAt(0));
                    int fileDifference = toFile - fromFile; // File difference should always be -1 or 1
                    if (Math.abs(fileDifference) != 1) throw new ArithmeticException("Pawn move formatted incorrectly");
                    squareChecked = toSquare - fileDifference - (whiteTurn ? 8 : -8);
                }
            }
            case 1: {
                if (token.length() == 3) { // No additional information beside piece and to square
                    List<Integer> knightPositions = GameLogic.getSetBits(bitboards[whiteTurn ? 1 : 7]);
                    for (int position : knightPositions) {
                        
                    }
                }
            }
        }

    return squareChecked;
    }

    public int getPieceType(String token) {
        if (token.equals("O-O") || token.equals("O-O-O")) {
            // King
            return 5;
        } else if (Character.isLowerCase(token.charAt(0))) {
            // Pawn move (e.g., "e4", "exd5", "a8=Q")
            return 0;
        } else {
            // Piece move (e.g., "Nf3", "Bxf7", "Rook moves")
            char firstChar = token.charAt(0);
            return switch (firstChar) {
                case 'N' -> 1; // Knight
                case 'B' -> 2; // Bishop
                case 'R' -> 3; // Rook
                case 'Q' -> 4; // Queen
                case 'K' -> 5; // King
                default -> throw new IllegalArgumentException("Invalid move token: " + token);
            };
        }
    }

//     1. e4 e5 2. Nf3 Nf6 3. Nxe5 d6 4. Nf3 Nxe4 5. d4 d5 6. Bd3 Nc6 7. O-O Be7 8. c4 Nf6 9. Nc3 O-O 10. Re1 Be6
//     11. cxd5 Nxd5 12. a3 Bf6 13. Be4 h6 14. Bc2 Nxc3 15. bxc3 Bc4 16. Nd2 Bd5 17. Rb1 Bg5 18. c4 Bxd2
//     19. cxd5 Bxe1 20. dxc6 Ba5 21. Qd3 g6 22. cxb7 Rb8 23. Bxh6 Re8 24. Qf3 Re6 25. Bb3 Rf6
//     26. Qg4 Rb6 27. Bg5 Qe8 28. Qf3 R8xb7 29. h4 Qd7 30. g4 Rxb3 31. Rxb3 Rxb3 32. Qxb3 Qxg4+
//     33. Kf1 Qxd4 34. Be3 Qa1+ 35. Kg2 Bb6 36. Bxb6 axb6 37. Qg3 Qc1 38. h5 Qc6+ 39. Kf1 Qh1+
}
