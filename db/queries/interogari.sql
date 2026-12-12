USE casa_de_schimb_valutar;

SELECT u.Id_Utilizator, u.Parola_Hash, u.Salt, u.Este_Activ,
       a.Id_Angajat, a.Nume, a.Prenume, a.Id_Ghiseu, r.Denumire_Rol
FROM UTILIZATOR u
JOIN ANGAJAT a ON u.Id_Angajat = a.Id_Angajat
JOIN ROL r ON u.Id_Rol = r.Id_Rol
WHERE u.Email = ? AND u.Username = ?;

SELECT v.Simbol, v.Denumire_Valuta, c.Curs_Cumparare, c.Curs_Vanzare, c.Curs_BNR, c.Data_Ora
FROM CURS_VALUTAR c
JOIN VALUTA v ON c.Id_Valuta = v.Id_Valuta
WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta)
ORDER BY v.Id_Valuta;

SELECT v.Simbol, v.Denumire_Valuta, s.Suma_Disponibila, s.Data_Ultima_Actualizare
FROM SOLD_GHISEU s
JOIN VALUTA v ON s.Id_Valuta = v.Id_Valuta
WHERE s.Id_Ghiseu = ?
ORDER BY v.Id_Valuta;

SELECT v.Id_Valuta, v.Simbol, c.Curs_Cumparare, c.Curs_Vanzare
FROM CURS_VALUTAR c
JOIN VALUTA v ON c.Id_Valuta = v.Id_Valuta
WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta)
ORDER BY v.Id_Valuta;

SELECT Procent_Discount, Necesita_Aprobare_Manager
FROM DISCOUNT
WHERE Id_Valuta = ? AND ? >= Suma_Minima AND (Suma_Maxima IS NULL OR ? <= Suma_Maxima)
ORDER BY Procent_Discount DESC
LIMIT 1;

SELECT Nume, Prenume, CNP_Client, Serie_Buletin, Cetatenie
FROM CLIENT
WHERE CNP_Client = ?;

SELECT Nume, Prenume, CNP_Client, Serie_Buletin, Cetatenie
FROM CLIENT
WHERE Serie_Buletin = ?;

SELECT u.Parola_Hash, u.Salt
FROM UTILIZATOR u
JOIN ROL r ON u.Id_Rol = r.Id_Rol
WHERE (u.Username = ? OR u.Email = ?) AND u.Este_Activ = 1 AND r.Denumire_Rol = 'Manager';

SELECT Id_Client
FROM CLIENT
WHERE CNP_Client = ?;

SELECT Id_Client
FROM CLIENT
WHERE Serie_Buletin = ?;

SELECT Id_Valuta
FROM VALUTA
WHERE Simbol = 'RON';

SELECT Suma_Disponibila
FROM SOLD_GHISEU
WHERE Id_Ghiseu = ? AND Id_Valuta = ?;

SELECT Id_Sold
FROM SOLD_GHISEU
WHERE Id_Ghiseu = ? AND Id_Valuta = ?;

SELECT g.Id_Ghiseu, g.Numar_Ghiseu, s.Id_Sucursala, s.Nume_Sucursala
FROM GHISEU g
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
WHERE g.Id_Ghiseu = ?;

SELECT a.Id_Ghiseu, g.Numar_Ghiseu, s.Id_Sucursala, s.Nume_Sucursala
FROM ANGAJAT a
LEFT JOIN GHISEU g ON a.Id_Ghiseu = g.Id_Ghiseu
LEFT JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
WHERE a.Id_Angajat = ?;

SELECT v.Simbol, v.Denumire_Valuta, sg.Suma_Disponibila,
       DATE_FORMAT(sg.Data_Ultima_Actualizare, '%Y-%m-%d %H:%i') AS DataAct
FROM SOLD_GHISEU sg
JOIN VALUTA v ON sg.Id_Valuta = v.Id_Valuta
WHERE sg.Id_Ghiseu = ?
ORDER BY v.Id_Valuta ASC;

SELECT Id_Sucursala, Nume_Sucursala
FROM SUCURSALA
ORDER BY Id_Sucursala ASC;

SELECT Id_Valuta, Simbol, Denumire_Valuta
FROM VALUTA
ORDER BY Id_Valuta ASC;

SELECT c.Id_Cerere, DATE_FORMAT(c.Data_Ora_Cerere, '%Y-%m-%d %H:%i') AS DataCerere,
       ss.Nume_Sucursala AS Sursa, sd.Nume_Sucursala AS Destinatie,
       v.Simbol, c.Suma_Solicitata, c.Status,
       CONCAT(a.Nume, ' ', a.Prenume) AS Solicitant
FROM CERERE_TRANSFER_BANI_SUCURSALE c
JOIN SUCURSALA ss ON c.Id_Sucursala_Sursa = ss.Id_Sucursala
JOIN SUCURSALA sd ON c.Id_Sucursala_Destinatie = sd.Id_Sucursala
JOIN VALUTA v ON c.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON c.Id_Angajat_Solicitant = a.Id_Angajat
WHERE c.Id_Sucursala_Destinatie = ? OR c.Id_Angajat_Solicitant = ?
ORDER BY c.Data_Ora_Cerere DESC;

SELECT als.Id_Alimentare, DATE_FORMAT(als.Data_Ora, '%Y-%m-%d %H:%i') AS DataOp,
       als.Tip_Transfer, v.Simbol, als.Suma_Transferata,
       CONCAT(a.Nume, ' ', a.Prenume) AS Casier
FROM ALIMENTARE_SEIF als
JOIN VALUTA v ON als.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON als.Id_Angajat = a.Id_Angajat
WHERE als.Id_Ghiseu = ?
ORDER BY als.Data_Ora DESC;

SELECT Id_Valuta, Simbol, Denumire_Valuta, Tara_Origine
FROM VALUTA
ORDER BY Id_Valuta;

SELECT c.Id_Curs, v.Simbol, v.Denumire_Valuta, c.Curs_Cumparare, c.Curs_Vanzare, c.Curs_BNR, c.Data_Ora,
       CONCAT(a.Nume, ' ', a.Prenume) AS Angajat
FROM CURS_VALUTAR c
JOIN VALUTA v ON c.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON c.Id_Angajat = a.Id_Angajat
WHERE c.Id_Curs IN (SELECT MAX(Id_Curs) FROM CURS_VALUTAR GROUP BY Id_Valuta)
ORDER BY v.Id_Valuta;

SELECT c.Id_Curs, v.Simbol, v.Denumire_Valuta, c.Curs_Cumparare, c.Curs_Vanzare, c.Curs_BNR, c.Data_Ora,
       CONCAT(a.Nume, ' ', a.Prenume) AS Angajat
FROM CURS_VALUTAR c
JOIN VALUTA v ON c.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON c.Id_Angajat = a.Id_Angajat
ORDER BY c.Data_Ora DESC, c.Id_Curs DESC;

SELECT d.Id_Discount, v.Simbol, d.Suma_Minima, d.Suma_Maxima, d.Procent_Discount, d.Necesita_Aprobare_Manager,
       CONCAT(a.Nume, ' ', a.Prenume) AS Angajat
FROM DISCOUNT d
JOIN VALUTA v ON d.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON d.Id_Angajat = a.Id_Angajat
ORDER BY v.Id_Valuta, d.Suma_Minima;

SELECT Id_Rol, Denumire_Rol
FROM ROL
ORDER BY Id_Rol;

SELECT g.Id_Ghiseu, g.Numar_Ghiseu, g.Stare_Ghiseu, s.Nume_Sucursala
FROM GHISEU g
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
ORDER BY s.Nume_Sucursala, g.Numar_Ghiseu;

SELECT Id_Sucursala, Nume_Sucursala, Oras
FROM SUCURSALA
ORDER BY Nume_Sucursala;

SELECT a.Id_Angajat, a.Nume, a.Prenume, a.CNP_Angajat, a.Functie,
       s.Nume_Sucursala, g.Numar_Ghiseu, u.Username, u.Email, u.Este_Activ, u.Ultima_Autentificare
FROM ANGAJAT a
LEFT JOIN GHISEU g ON a.Id_Ghiseu = g.Id_Ghiseu
LEFT JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
LEFT JOIN UTILIZATOR u ON a.Id_Angajat = u.Id_Angajat
WHERE 1=1
ORDER BY a.Id_Angajat;

SELECT COALESCE(MAX(Id_Utilizator), 0) + 1
FROM UTILIZATOR;

SELECT COUNT(*)
FROM TRANZACTIE
WHERE Id_Angajat = ?;

SELECT COUNT(*)
FROM ALIMENTARE_SEIF
WHERE Id_Angajat = ?;

SELECT COUNT(*)
FROM CURS_VALUTAR
WHERE Id_Angajat = ?;

SELECT COUNT(*)
FROM DISCOUNT
WHERE Id_Angajat = ?;

SELECT COUNT(*)
FROM CERERE_TRANSFER_BANI_SUCURSALE
WHERE Id_Angajat_Solicitant = ?;

SELECT g.Id_Ghiseu, s.Nume_Sucursala, s.Oras, g.Numar_Ghiseu, g.Stare_Ghiseu,
       COALESCE(GROUP_CONCAT(CONCAT(a.Nume, ' ', a.Prenume) SEPARATOR ', '), 'Fara angajat') AS Angajati
FROM GHISEU g
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
LEFT JOIN ANGAJAT a ON a.Id_Ghiseu = g.Id_Ghiseu
GROUP BY g.Id_Ghiseu, s.Nume_Sucursala, s.Oras, g.Numar_Ghiseu, g.Stare_Ghiseu
ORDER BY s.Nume_Sucursala, g.Numar_Ghiseu;

SELECT COUNT(*)
FROM GHISEU
WHERE Id_Sucursala = ? AND Numar_Ghiseu = ?;

SELECT ct.Id_Cerere, ct.Data_Ora_Cerere, s1.Nume_Sucursala AS Sursa, s2.Nume_Sucursala AS Destinatie,
       v.Simbol, ct.Suma_Solicitata, CONCAT(a.Nume, ' ', a.Prenume) AS Solicitant, ct.Status
FROM CERERE_TRANSFER_BANI_SUCURSALE ct
JOIN SUCURSALA s1 ON ct.Id_Sucursala_Sursa = s1.Id_Sucursala
JOIN SUCURSALA s2 ON ct.Id_Sucursala_Destinatie = s2.Id_Sucursala
JOIN VALUTA v ON ct.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON ct.Id_Angajat_Solicitant = a.Id_Angajat
WHERE ct.Status = ?
ORDER BY CASE ct.Status WHEN 'IN_ASTEPTARE' THEN 1 ELSE 2 END, ct.Data_Ora_Cerere DESC;

SELECT Suma_Solicitata, Id_Sucursala_Sursa, Id_Sucursala_Destinatie, Id_Valuta, Id_Angajat_Solicitant
FROM CERERE_TRANSFER_BANI_SUCURSALE
WHERE Id_Cerere = ? AND Status = 'IN_ASTEPTARE';

SELECT SUM(sg.Suma_Disponibila) AS Total
FROM SOLD_GHISEU sg
JOIN GHISEU g ON sg.Id_Ghiseu = g.Id_Ghiseu
WHERE g.Id_Sucursala = ? AND sg.Id_Valuta = ?;

SELECT sg.Id_Sold, sg.Suma_Disponibila
FROM SOLD_GHISEU sg
JOIN GHISEU g ON sg.Id_Ghiseu = g.Id_Ghiseu
WHERE g.Id_Sucursala = ? AND sg.Id_Valuta = ? AND sg.Suma_Disponibila > 0
ORDER BY sg.Suma_Disponibila DESC;

SELECT g.Id_Ghiseu
FROM ANGAJAT a
JOIN GHISEU g ON a.Id_Ghiseu = g.Id_Ghiseu
WHERE a.Id_Angajat = ? AND g.Id_Sucursala = ?;

SELECT Id_Ghiseu
FROM GHISEU
WHERE Id_Sucursala = ?
ORDER BY CASE Stare_Ghiseu WHEN 'ACTIV' THEN 1 ELSE 2 END, Numar_Ghiseu
LIMIT 1;

SELECT s.Nume_Sucursala, g.Numar_Ghiseu, v.Simbol, sg.Suma_Disponibila, sg.Data_Ultima_Actualizare
FROM SOLD_GHISEU sg
JOIN GHISEU g ON sg.Id_Ghiseu = g.Id_Ghiseu
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
JOIN VALUTA v ON sg.Id_Valuta = v.Id_Valuta
ORDER BY s.Nume_Sucursala, g.Numar_Ghiseu, v.Id_Valuta;

SELECT als.Id_Alimentare, als.Data_Ora, als.Tip_Transfer, s.Nume_Sucursala, g.Numar_Ghiseu,
       v.Simbol, als.Suma_Transferata, CONCAT(a.Nume, ' ', a.Prenume) AS Angajat
FROM ALIMENTARE_SEIF als
JOIN GHISEU g ON als.Id_Ghiseu = g.Id_Ghiseu
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
JOIN VALUTA v ON als.Id_Valuta = v.Id_Valuta
JOIN ANGAJAT a ON als.Id_Angajat = a.Id_Angajat
ORDER BY als.Data_Ora DESC;

SELECT Nume_Sucursala
FROM SUCURSALA
ORDER BY Nume_Sucursala ASC;

SELECT t.Id_Tranzactie, DATE_FORMAT(t.Data_Ora, '%Y-%m-%d %H:%i') AS DataOra,
       s.Nume_Sucursala, CONCAT('Ghișeu ', g.Numar_Ghiseu) AS Ghiseu, t.Tip_Operatie,
       CONCAT(c.Nume, ' ', c.Prenume) AS Client, CONCAT(a.Nume, ' ', a.Prenume) AS Casier, t.Suma_Totala
FROM TRANZACTIE t
JOIN GHISEU g ON t.Id_Ghiseu = g.Id_Ghiseu
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
JOIN CLIENT c ON t.Id_Client = c.Id_Client
JOIN ANGAJAT a ON t.Id_Angajat = a.Id_Angajat
WHERE 1=1
ORDER BY t.Data_Ora DESC;

SELECT v.Simbol, v.Denumire_Valuta, dt.Suma_Valuta, dt.Curs_Aplicant, dt.Valoare_Calculata
FROM DETALII_TRANZACTIE dt
JOIN VALUTA v ON dt.Id_Valuta = v.Id_Valuta
WHERE dt.Id_Tranzactie = ?;

SELECT COALESCE(SUM(sg.Suma_Disponibila), 0) AS TotalRon
FROM SOLD_GHISEU sg
JOIN VALUTA v ON sg.Id_Valuta = v.Id_Valuta
WHERE v.Simbol = 'RON';

SELECT v.Simbol, v.Denumire_Valuta, COUNT(dt.Id_Detalii) AS NrOp,
       COALESCE(SUM(CASE WHEN t.Tip_Operatie = 'CUMPARARE' THEN dt.Suma_Valuta ELSE 0 END), 0) AS TotCump,
       COALESCE(SUM(CASE WHEN t.Tip_Operatie = 'VANZARE' THEN dt.Suma_Valuta ELSE 0 END), 0) AS TotVanz,
       COALESCE(SUM(dt.Valoare_Calculata), 0) AS RulajRon
FROM VALUTA v
LEFT JOIN DETALII_TRANZACTIE dt ON v.Id_Valuta = dt.Id_Valuta
LEFT JOIN TRANZACTIE t ON dt.Id_Tranzactie = t.Id_Tranzactie
WHERE v.Simbol <> 'RON'
GROUP BY v.Id_Valuta, v.Simbol, v.Denumire_Valuta
ORDER BY RulajRon DESC;

SELECT s.Nume_Sucursala, CONCAT(a.Nume, ' ', a.Prenume) AS Casier,
       COUNT(t.Id_Tranzactie) AS NrTr,
       COALESCE(SUM(t.Suma_Totala), 0) AS TotalRon,
       COALESCE(ROUND(AVG(t.Suma_Totala), 2), 0) AS MedieRon
FROM ANGAJAT a
JOIN GHISEU g ON a.Id_Ghiseu = g.Id_Ghiseu
JOIN SUCURSALA s ON g.Id_Sucursala = s.Id_Sucursala
LEFT JOIN TRANZACTIE t ON a.Id_Angajat = t.Id_Angajat
WHERE a.Functie = 'Casier'
GROUP BY s.Nume_Sucursala, a.Id_Angajat, a.Nume, a.Prenume
ORDER BY TotalRon DESC;