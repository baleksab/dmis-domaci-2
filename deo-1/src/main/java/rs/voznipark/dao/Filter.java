package rs.voznipark.dao;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class Filter {

    private final List<String> uslovi = new ArrayList<>();
    private final List<Object> parametri = new ArrayList<>();

    Filter dodaj(final String uslov, final Object vrednost) {
        if (vrednost != null) {
            uslovi.add(uslov);
            parametri.add(vrednost instanceof Enum<?> konstanta ? konstanta.name() : vrednost);
        }
        return this;
    }

    String where() {
        return uslovi.isEmpty() ? "" : " WHERE " + String.join(" AND ", uslovi);
    }

    int postavi(final PreparedStatement upit) throws SQLException {
        for (var i = 0; i < parametri.size(); i++) {
            upit.setObject(i + 1, parametri.get(i));
        }
        return parametri.size() + 1;
    }
}
