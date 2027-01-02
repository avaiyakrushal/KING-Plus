package com.kingplus.social;

import static com.kingplus.social.KingChessRules.*;

public class ChessRules254Test {
    static Result line(String moves) {
        Result r = new Result(START, "KQkq", -1, 'w', "active");
        for (String m : moves.split(" ")) {
            r = play(r.board, r.next, r.rights, r.enPassant,
                     square(m.substring(0,2)), square(m.substring(2)));
        }
        return r;
    }

    public static void main(String[] args) {
        int openings = 0, replies = 0;
        for (int a=48; a<64; a++) for (int b=0; b<64; b++) {
            Result r;
            try { r = play(START, 'w', "KQkq", -1, a, b); }
            catch (IllegalArgumentException invalid) { continue; }
            openings++;
            for (int c=0; c<16; c++) for (int d=0; d<64; d++) {
                try {
                    play(r.board, r.next, r.rights, r.enPassant, c, d);
                    replies++;
                } catch (IllegalArgumentException invalid) { continue; }
            }
        }
        if (openings!=20 || replies!=400) throw new AssertionError(openings+" / "+replies);
        if (!line("f2f3 e7e5 g2g4 d8h4").status.equals("checkmate")) throw new AssertionError("mate");
        String ep = line("e2e4 a7a6 e4e5 d7d5 e5d6").board;
        if (ep.charAt(square("d5"))!='.' || ep.charAt(square("d6"))!='P') throw new AssertionError("en passant");
        Result castle = line("e2e4 e7e5 g1f3 b8c6 f1e2 g8f6 e1g1");
        if (!castle.board.endsWith("RK.") || castle.rights.contains("K") || castle.rights.contains("Q"))
            throw new AssertionError("castle");
        System.out.println("PASS Chess: 20 openings, 400 replies, mate, en passant, castling");
    }
}
