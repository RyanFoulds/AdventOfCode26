package xyz.foulds.aoc.year26.day07;

import com.microsoft.z3.Context;
import com.microsoft.z3.RealExpr;
import com.microsoft.z3.Status;

import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

public class Solver {

    private final Coord shovel;
    private final Coord x;

    public Solver(List<String> lines) {
        try (Context ctx = new Context()) {
            final var solver = ctx.mkSolver();
            final var vars = new HashMap<String, Pair<RealExpr, RealExpr>>();
            final var two = ctx.mkReal(2);

            final Function<String, Pair<RealExpr, RealExpr>> getExpr = name ->
                    vars.computeIfAbsent(name, s -> new Pair<>(ctx.mkRealConst(s + "_x"), ctx.mkRealConst(s + "_y")));

            for (String line : lines) {
                final var split = line.split(" ");
                final var id = split[0];
                final Pair<RealExpr, RealExpr> exprs = getExpr.apply(id);
                switch (split.length) {
                    case 4 -> { // At
                        final var coord = Coord.fromString(split[3]);
                        solver.add(ctx.mkEq(exprs.x(), ctx.mkReal(coord.x)));
                        solver.add(ctx.mkEq(exprs.y(), ctx.mkReal(coord.y)));
                    }
                    case 5 -> { // From
                        final var coord = Coord.fromString(split[2]);
                        final var otherId = split[4];
                        final Pair<RealExpr, RealExpr> otherExprs = getExpr.apply(otherId);
                        solver.add(ctx.mkEq(exprs.x(), ctx.mkAdd(otherExprs.x(), ctx.mkReal(coord.x()))));
                        solver.add(ctx.mkEq(exprs.y(), ctx.mkAdd(otherExprs.y(), ctx.mkReal(coord.y()))));
                    }
                    case 6 -> {// Between
                        final Pair<RealExpr, RealExpr> oneExpr = getExpr.apply(split[3]);
                        final Pair<RealExpr, RealExpr> twoExpr = getExpr.apply(split[5]);

                        solver.add(ctx.mkEq(ctx.mkMul(exprs.x(), two), ctx.mkAdd(oneExpr.x(), twoExpr.x())));
                        solver.add(ctx.mkEq(ctx.mkMul(exprs.y(), two), ctx.mkAdd(oneExpr.y(), twoExpr.y())));
                    }
                    default -> throw new IllegalArgumentException();
                }
            }

            final var sol = solver.check();
            if (sol != Status.SATISFIABLE) throw new IllegalArgumentException();

            final var model = solver.getModel();
            final var shovel = vars.get("SHOVEL");
            final var X = vars.get("X");

            final var shovelX = model.eval(shovel.x(), true);
            final var shovelY = model.eval(shovel.y(), true);
            this.shovel = new Coord(Integer.parseInt(shovelX.toString()), Integer.parseInt(shovelY.toString()));

            if (X == null) {
                this.x = null;
            } else {
                final var Xx = model.eval(X.x(), true);
                final var Xy = model.eval(X.y(), true);
                this.x = new Coord(Integer.parseInt(Xx.toString()), Integer.parseInt(Xy.toString()));
            }

        }
    }

    public String getShovel() {
        return "%d,%d".formatted(shovel.x(), shovel.y());
    }

    public String getX() {
        return x == null ? "NotFound" : "%d,%d".formatted(x.x(), x.y());
    }

    private record Pair<A,B>(A x, B y) {}

    private record Coord(int x, int y) {
        private static Coord fromString(String in) {
            final var split = in.split(",");
            return new Coord(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
        }
    }
}
