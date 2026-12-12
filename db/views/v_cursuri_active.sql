USE casa_de_schimb_valutar;

DROP VIEW IF EXISTS v_cursuri_active;

CREATE OR REPLACE VIEW v_cursuri_active AS
SELECT
    v.Simbol,
    v.Denumire_Valuta,
    c.Curs_Cumparare,
    c.Curs_Vanzare,
    c.Curs_BNR,
    c.Data_Ora AS Ultima_Actualizare,
    CONCAT(a.Nume, ' ', a.Prenume) AS Actualizat_De
FROM curs_valutar c
JOIN valuta v ON c.Id_Valuta = v.Id_Valuta
JOIN angajat a ON c.Id_Angajat = a.Id_Angajat
WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM curs_valutar GROUP BY Id_Valuta);