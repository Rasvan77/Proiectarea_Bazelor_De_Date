-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 11, 2026 at 04:04 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `casa_de_schimb_valutar`
--

-- --------------------------------------------------------

--
-- Table structure for table `alimentare_seif`
--

CREATE TABLE `alimentare_seif` (
  `Id_Alimentare` int(11) NOT NULL,
  `Tip_Transfer` varchar(20) NOT NULL CHECK (`Tip_Transfer` in ('ALIMENTARE','PREDARE')),
  `Suma_Transferata` decimal(12,2) NOT NULL CHECK (`Suma_Transferata` > 0),
  `Data_Ora` datetime NOT NULL DEFAULT current_timestamp(),
  `Id_Ghiseu` int(11) NOT NULL,
  `Id_Valuta` int(11) NOT NULL,
  `Id_Angajat` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `alimentare_seif`
--

INSERT INTO `alimentare_seif` (`Id_Alimentare`, `Tip_Transfer`, `Suma_Transferata`, `Data_Ora`, `Id_Ghiseu`, `Id_Valuta`, `Id_Angajat`) VALUES
(1, 'ALIMENTARE', 15000.00, '2026-11-10 08:15:00', 1, 1, 2),
(2, 'ALIMENTARE', 3000.00, '2026-11-11 08:20:00', 1, 2, 2),
(3, 'PREDARE', 10000.00, '2026-11-11 18:00:00', 2, 1, 3),
(4, 'ALIMENTARE', 2000.00, '2026-11-12 08:10:00', 3, 4, 4);

-- --------------------------------------------------------

--
-- Table structure for table `angajat`
--

CREATE TABLE `angajat` (
  `Id_Angajat` int(11) NOT NULL,
  `Nume` varchar(50) NOT NULL,
  `Prenume` varchar(50) NOT NULL,
  `CNP_Angajat` char(13) NOT NULL,
  `Functie` varchar(50) NOT NULL,
  `Data_Angajarii` date NOT NULL,
  `Id_Ghiseu` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `angajat`
--

INSERT INTO `angajat` (`Id_Angajat`, `Nume`, `Prenume`, `CNP_Angajat`, `Functie`, `Data_Angajarii`, `Id_Ghiseu`) VALUES
(1, 'Popescu', 'Andrei', '1880512123456', 'Manager', '2022-03-15', NULL),
(2, 'Ionescu', 'Maria', '2950821123457', 'Casier', '2023-06-01', 1),
(3, 'Dumitru', 'Vlad', '1921104123458', 'Casier', '2023-09-10', 2),
(4, 'Stan', 'Elena', '2970219123459', 'Casier', '2024-01-20', 3),
(5, 'Radu', 'Cristian', '1900430123460', 'Manager', '2021-11-05', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `cerere_transfer_bani_sucursale`
--

CREATE TABLE `cerere_transfer_bani_sucursale` (
  `Id_Cerere` int(11) NOT NULL,
  `Data_Ora_Cerere` datetime NOT NULL DEFAULT current_timestamp(),
  `Status` varchar(20) NOT NULL CHECK (`Status` in ('IN_ASTEPTARE','APROBAT','RESPINS')),
  `Suma_Solicitata` decimal(12,2) NOT NULL CHECK (`Suma_Solicitata` > 0),
  `Id_Sucursala_Sursa` int(11) NOT NULL,
  `Id_Sucursala_Destinatie` int(11) NOT NULL,
  `Id_Valuta` int(11) NOT NULL,
  `Id_Angajat_Solicitant` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `cerere_transfer_bani_sucursale`
--

INSERT INTO `cerere_transfer_bani_sucursale` (`Id_Cerere`, `Data_Ora_Cerere`, `Status`, `Suma_Solicitata`, `Id_Sucursala_Sursa`, `Id_Sucursala_Destinatie`, `Id_Valuta`, `Id_Angajat_Solicitant`) VALUES
(1, '2026-11-10 12:00:00', 'APROBAT', 5000.00, 1, 2, 2, 4),
(2, '2026-11-11 15:30:00', 'IN_ASTEPTARE', 3000.00, 3, 1, 4, 2),
(3, '2026-11-12 10:00:00', 'RESPINS', 10000.00, 4, 2, 3, 4),
(4, '2026-11-12 11:45:00', 'IN_ASTEPTARE', 4000.00, 1, 3, 2, 3);

-- --------------------------------------------------------

--
-- Table structure for table `client`
--

CREATE TABLE `client` (
  `Id_Client` int(11) NOT NULL,
  `Nume` varchar(50) NOT NULL,
  `Prenume` varchar(50) NOT NULL,
  `CNP_Client` char(13) DEFAULT NULL,
  `Serie_Buletin` varchar(15) DEFAULT NULL,
  `Cetatenie` varchar(50) NOT NULL DEFAULT 'Română'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `client`
--

INSERT INTO `client` (`Id_Client`, `Nume`, `Prenume`, `CNP_Client`, `Serie_Buletin`, `Cetatenie`) VALUES
(1, 'Mureșan', 'Dan', '1850412124567', 'MM458921', 'Română'),
(2, 'Kovacs', 'Timea', '2910715125678', 'MM781234', 'Română'),
(3, 'Muller', 'Hans', NULL, 'P9823412', 'Germană'),
(4, 'Vasile', 'Ioana', '2891203401234', 'MM554321', 'Română'),
(5, 'Smith', 'John', NULL, 'UK441298', 'Britanică'),
(6, 'Georgescu', 'Paul', '1790322356789', 'MM332198', 'Română'),
(7, 'Moldovan', 'Andreea', '2940618123999', 'MM998877', 'Română');

-- --------------------------------------------------------

--
-- Table structure for table `curs_valutar`
--

CREATE TABLE `curs_valutar` (
  `Id_Curs` int(11) NOT NULL,
  `Curs_Cumparare` decimal(8,4) NOT NULL CHECK (`Curs_Cumparare` > 0),
  `Curs_Vanzare` decimal(8,4) NOT NULL CHECK (`Curs_Vanzare` > `Curs_Cumparare`),
  `Curs_BNR` decimal(8,4) DEFAULT NULL,
  `Data_Ora` datetime NOT NULL DEFAULT current_timestamp(),
  `Id_Valuta` int(11) NOT NULL,
  `Id_Angajat` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `curs_valutar`
--

INSERT INTO `curs_valutar` (`Id_Curs`, `Curs_Cumparare`, `Curs_Vanzare`, `Curs_BNR`, `Data_Ora`, `Id_Valuta`, `Id_Angajat`) VALUES
(1, 4.9500, 4.9950, 4.9765, '2026-11-10 08:30:00', 2, 1),
(2, 4.9550, 5.0000, 4.9780, '2026-11-12 08:30:00', 2, 1),
(3, 4.5500, 4.6100, 4.5820, '2026-11-12 08:30:00', 3, 1),
(4, 5.7800, 5.8600, 5.8210, '2026-11-12 08:30:00', 4, 5),
(5, 5.1500, 5.2200, 5.1890, '2026-11-12 08:30:00', 5, 5),
(6, 1.1400, 1.1800, 1.1600, '2026-12-09 15:38:19', 6, 1);

-- --------------------------------------------------------

--
-- Table structure for table `detalii_tranzactie`
--

CREATE TABLE `detalii_tranzactie` (
  `Id_Detalii` int(11) NOT NULL,
  `Suma_Valuta` decimal(12,2) NOT NULL CHECK (`Suma_Valuta` > 0),
  `Curs_Aplicant` decimal(8,4) NOT NULL,
  `Valoare_Calculata` decimal(12,2) NOT NULL,
  `Id_Tranzactie` int(11) NOT NULL,
  `Id_Valuta` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detalii_tranzactie`
--

INSERT INTO `detalii_tranzactie` (`Id_Detalii`, `Suma_Valuta`, `Curs_Aplicant`, `Valoare_Calculata`, `Id_Tranzactie`, `Id_Valuta`) VALUES
(1, 500.00, 4.9500, 2475.00, 1, 2),
(2, 1000.00, 5.0000, 5000.00, 2, 2),
(3, 1000.00, 4.5500, 4550.00, 3, 3),
(4, 2000.00, 5.8600, 11720.00, 4, 4),
(5, 1000.00, 4.9550, 4955.00, 5, 2),
(6, 500.00, 5.1000, 2550.00, 5, 5),
(7, 300.00, 5.0000, 1500.00, 6, 2),
(8, 2000.00, 5.1500, 10300.00, 7, 5),
(9, 100.00, 4.9550, 495.50, 8, 2);

-- --------------------------------------------------------

--
-- Table structure for table `discount`
--

CREATE TABLE `discount` (
  `Id_Discount` int(11) NOT NULL,
  `Suma_Minima` decimal(12,2) NOT NULL,
  `Suma_Maxima` decimal(12,2) DEFAULT NULL,
  `Procent_Discount` decimal(4,2) NOT NULL CHECK (`Procent_Discount` > 0),
  `Necesita_Aprobare_Manager` int(11) NOT NULL DEFAULT 0,
  `Id_Valuta` int(11) NOT NULL,
  `Id_Angajat` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `discount`
--

INSERT INTO `discount` (`Id_Discount`, `Suma_Minima`, `Suma_Maxima`, `Procent_Discount`, `Necesita_Aprobare_Manager`, `Id_Valuta`, `Id_Angajat`) VALUES
(1, 1000.00, 2999.99, 0.50, 0, 2, 1),
(2, 3000.00, 9999.99, 1.00, 1, 2, 1),
(3, 1500.00, 4999.99, 0.75, 0, 3, 5),
(4, 2000.00, NULL, 1.25, 1, 4, 5);

-- --------------------------------------------------------

--
-- Table structure for table `ghiseu`
--

CREATE TABLE `ghiseu` (
  `Id_Ghiseu` int(11) NOT NULL,
  `Numar_Ghiseu` int(11) NOT NULL CHECK (`Numar_Ghiseu` > 0),
  `Stare_Ghiseu` varchar(20) NOT NULL DEFAULT 'ACTIV',
  `Id_Sucursala` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ghiseu`
--

INSERT INTO `ghiseu` (`Id_Ghiseu`, `Numar_Ghiseu`, `Stare_Ghiseu`, `Id_Sucursala`) VALUES
(1, 1, 'ACTIV', 1),
(2, 2, 'ACTIV', 1),
(3, 1, 'ACTIV', 2),
(4, 1, 'INACTIV', 3),
(5, 1, 'ACTIV', 4);

-- --------------------------------------------------------

--
-- Table structure for table `rol`
--

CREATE TABLE `rol` (
  `Id_Rol` int(11) NOT NULL,
  `Denumire_Rol` varchar(50) NOT NULL,
  `Descriere` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `rol`
--

INSERT INTO `rol` (`Id_Rol`, `Denumire_Rol`, `Descriere`) VALUES
(1, 'Casier', 'Acces operațional la ghișeu: schimb valutar, alimentare/predare seif și vizualizare sold'),
(2, 'Manager', 'Acces complet: aprobare discounturi, transferuri între sucursale, actualizare curs valutar și rapoarte');

-- --------------------------------------------------------

--
-- Table structure for table `sold_ghiseu`
--

CREATE TABLE `sold_ghiseu` (
  `Id_Sold` int(11) NOT NULL,
  `Suma_Disponibila` decimal(12,2) NOT NULL CHECK (`Suma_Disponibila` >= 0),
  `Data_Ultima_Actualizare` datetime NOT NULL DEFAULT current_timestamp(),
  `Id_Ghiseu` int(11) NOT NULL,
  `Id_Valuta` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sold_ghiseu`
--

INSERT INTO `sold_ghiseu` (`Id_Sold`, `Suma_Disponibila`, `Data_Ultima_Actualizare`, `Id_Ghiseu`, `Id_Valuta`) VALUES
(1, 44504.50, '2026-12-11 16:36:53', 1, 1),
(2, 8600.00, '2026-12-11 16:36:53', 1, 2),
(3, 4200.00, '2026-11-12 08:00:00', 1, 3),
(4, 32000.00, '2026-11-12 08:00:00', 2, 1),
(5, 6000.00, '2026-11-12 08:00:00', 2, 2),
(6, 28000.00, '2026-11-12 08:00:00', 3, 1),
(7, 950.00, '2026-11-12 08:00:00', 3, 4),
(8, 3500.00, '2026-11-12 08:00:00', 3, 5);

-- --------------------------------------------------------

--
-- Table structure for table `sucursala`
--

CREATE TABLE `sucursala` (
  `Id_Sucursala` int(11) NOT NULL,
  `Nume_Sucursala` varchar(100) NOT NULL,
  `Adresa` varchar(200) NOT NULL,
  `Oras` varchar(50) NOT NULL,
  `Telefon` varchar(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sucursala`
--

INSERT INTO `sucursala` (`Id_Sucursala`, `Nume_Sucursala`, `Adresa`, `Oras`, `Telefon`) VALUES
(1, 'Sucursala Nord Valutar', 'Str. Florilor nr. 14', 'Baia Mare', '0262412345'),
(2, 'Sucursala Centru Vest', 'Bd. Castanilor nr. 7', 'Baia Mare', '0262498765'),
(3, 'Sucursala Parc Sud', 'Piața Soarelui nr. 3', 'Baia Mare', '0262311223'),
(4, 'Sucursala Rivulus Est', 'Str. Teilor nr. 22', 'Baia Mare', '0262445566');

-- --------------------------------------------------------

--
-- Table structure for table `tranzactie`
--

CREATE TABLE `tranzactie` (
  `Id_Tranzactie` int(11) NOT NULL,
  `Data_Ora` datetime NOT NULL DEFAULT current_timestamp(),
  `Tip_Operatie` varchar(10) NOT NULL CHECK (`Tip_Operatie` in ('CUMPARARE','VANZARE')),
  `Suma_Totala` decimal(12,2) NOT NULL CHECK (`Suma_Totala` > 0),
  `Id_Client` int(11) NOT NULL,
  `Id_Angajat` int(11) NOT NULL,
  `Id_Ghiseu` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tranzactie`
--

INSERT INTO `tranzactie` (`Id_Tranzactie`, `Data_Ora`, `Tip_Operatie`, `Suma_Totala`, `Id_Client`, `Id_Angajat`, `Id_Ghiseu`) VALUES
(1, '2026-11-10 10:15:00', 'CUMPARARE', 2475.00, 1, 2, 1),
(2, '2026-11-10 14:20:00', 'VANZARE', 5000.00, 2, 3, 2),
(3, '2026-11-11 11:05:00', 'CUMPARARE', 4550.00, 3, 2, 1),
(4, '2026-11-11 16:40:00', 'VANZARE', 11720.00, 4, 4, 3),
(5, '2026-11-12 09:50:00', 'CUMPARARE', 7505.00, 5, 2, 1),
(6, '2026-11-12 11:30:00', 'VANZARE', 1500.00, 6, 3, 2),
(7, '2026-11-12 12:10:00', 'CUMPARARE', 10300.00, 1, 4, 3),
(8, '2026-12-11 16:36:53', 'CUMPARARE', 495.50, 1, 2, 1);

-- --------------------------------------------------------

--
-- Table structure for table `utilizator`
--

CREATE TABLE `utilizator` (
  `Id_Utilizator` int(11) NOT NULL,
  `Username` varchar(50) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `Parola_Hash` varchar(255) NOT NULL,
  `Salt` varchar(255) NOT NULL,
  `Data_Creare` datetime NOT NULL DEFAULT current_timestamp(),
  `Ultima_Autentificare` datetime DEFAULT NULL,
  `Este_Activ` tinyint(1) NOT NULL DEFAULT 1,
  `Id_Angajat` int(11) NOT NULL,
  `Id_Rol` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `utilizator`
--

INSERT INTO `utilizator` (`Id_Utilizator`, `Username`, `Email`, `Parola_Hash`, `Salt`, `Data_Creare`, `Ultima_Autentificare`, `Este_Activ`, `Id_Angajat`, `Id_Rol`) VALUES
(1, 'andrei.popescu', 'andrei.popescu@valutar.ro', 'i7qgYzUddffgRZIchSLCKG3XUhxjOSPwCb1Y0geSvEY=', 'G/M7cPg1+pX5XQZPssrFoQ==', '2022-03-15 09:00:00', '2026-12-11 17:01:02', 1, 1, 2),
(2, 'maria.ionescu', 'maria.ionescu@valutar.ro', 'i7qgYzUddffgRZIchSLCKG3XUhxjOSPwCb1Y0geSvEY=', 'G/M7cPg1+pX5XQZPssrFoQ==', '2023-06-01 08:30:00', '2026-12-11 16:36:04', 1, 2, 1),
(3, 'vlad.dumitru', 'vlad.dumitru@valutar.ro', 'PtdoHgxYXUTkcHOR4HQOB9I5iQUL6Z67rlr78NR1xmU=', 'dbU70J5KFI9BfoZJda9wYQ==', '2023-09-10 08:45:00', '2026-11-12 11:20:00', 1, 3, 1),
(4, 'elena.stan', 'elena.stan@valutar.ro', 'PtdoHgxYXUTkcHOR4HQOB9I5iQUL6Z67rlr78NR1xmU=', 'dbU70J5KFI9BfoZJda9wYQ==', '2024-01-20 09:15:00', '2026-11-12 12:05:00', 1, 4, 1),
(5, 'cristian.radu', 'cristian.radu@valutar.ro', 'PtdoHgxYXUTkcHOR4HQOB9I5iQUL6Z67rlr78NR1xmU=', 'dbU70J5KFI9BfoZJda9wYQ==', '2021-11-05 10:00:00', '2026-11-12 08:28:00', 1, 5, 2);

-- --------------------------------------------------------

--
-- Table structure for table `valuta`
--

CREATE TABLE `valuta` (
  `Id_Valuta` int(11) NOT NULL,
  `Simbol` varchar(5) NOT NULL,
  `Denumire_Valuta` varchar(50) NOT NULL,
  `Tara_Origine` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `valuta`
--

INSERT INTO `valuta` (`Id_Valuta`, `Simbol`, `Denumire_Valuta`, `Tara_Origine`) VALUES
(1, 'RON', 'Leu Românesc', 'România'),
(2, 'EUR', 'Euro', 'Uniunea Europeană'),
(3, 'USD', 'Dolar American', 'Statele Unite ale Americii'),
(4, 'GBP', 'Liră Sterlină', 'Marea Britanie'),
(5, 'CHF', 'Franc Elvețian', 'Elveția'),
(6, 'PLN', 'Zlot Polonez', 'Polonia');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `alimentare_seif`
--
ALTER TABLE `alimentare_seif`
  ADD PRIMARY KEY (`Id_Alimentare`),
  ADD KEY `Id_Ghiseu` (`Id_Ghiseu`),
  ADD KEY `Id_Valuta` (`Id_Valuta`),
  ADD KEY `Id_Angajat` (`Id_Angajat`);

--
-- Indexes for table `angajat`
--
ALTER TABLE `angajat`
  ADD PRIMARY KEY (`Id_Angajat`),
  ADD UNIQUE KEY `CNP_Angajat` (`CNP_Angajat`),
  ADD KEY `Id_Ghiseu` (`Id_Ghiseu`);

--
-- Indexes for table `cerere_transfer_bani_sucursale`
--
ALTER TABLE `cerere_transfer_bani_sucursale`
  ADD PRIMARY KEY (`Id_Cerere`),
  ADD KEY `Id_Sucursala_Sursa` (`Id_Sucursala_Sursa`),
  ADD KEY `Id_Sucursala_Destinatie` (`Id_Sucursala_Destinatie`),
  ADD KEY `Id_Valuta` (`Id_Valuta`),
  ADD KEY `Id_Angajat_Solicitant` (`Id_Angajat_Solicitant`);

--
-- Indexes for table `client`
--
ALTER TABLE `client`
  ADD PRIMARY KEY (`Id_Client`),
  ADD UNIQUE KEY `CNP_Client` (`CNP_Client`);

--
-- Indexes for table `curs_valutar`
--
ALTER TABLE `curs_valutar`
  ADD PRIMARY KEY (`Id_Curs`),
  ADD KEY `Id_Valuta` (`Id_Valuta`),
  ADD KEY `Id_Angajat` (`Id_Angajat`);

--
-- Indexes for table `detalii_tranzactie`
--
ALTER TABLE `detalii_tranzactie`
  ADD PRIMARY KEY (`Id_Detalii`),
  ADD KEY `Id_Tranzactie` (`Id_Tranzactie`),
  ADD KEY `Id_Valuta` (`Id_Valuta`);

--
-- Indexes for table `discount`
--
ALTER TABLE `discount`
  ADD PRIMARY KEY (`Id_Discount`),
  ADD KEY `Id_Valuta` (`Id_Valuta`),
  ADD KEY `Id_Angajat` (`Id_Angajat`);

--
-- Indexes for table `ghiseu`
--
ALTER TABLE `ghiseu`
  ADD PRIMARY KEY (`Id_Ghiseu`),
  ADD KEY `Id_Sucursala` (`Id_Sucursala`);

--
-- Indexes for table `rol`
--
ALTER TABLE `rol`
  ADD PRIMARY KEY (`Id_Rol`),
  ADD UNIQUE KEY `Denumire_Rol` (`Denumire_Rol`);

--
-- Indexes for table `sold_ghiseu`
--
ALTER TABLE `sold_ghiseu`
  ADD PRIMARY KEY (`Id_Sold`),
  ADD KEY `Id_Ghiseu` (`Id_Ghiseu`),
  ADD KEY `Id_Valuta` (`Id_Valuta`);

--
-- Indexes for table `sucursala`
--
ALTER TABLE `sucursala`
  ADD PRIMARY KEY (`Id_Sucursala`);

--
-- Indexes for table `tranzactie`
--
ALTER TABLE `tranzactie`
  ADD PRIMARY KEY (`Id_Tranzactie`),
  ADD KEY `Id_Client` (`Id_Client`),
  ADD KEY `Id_Angajat` (`Id_Angajat`),
  ADD KEY `Id_Ghiseu` (`Id_Ghiseu`);

--
-- Indexes for table `utilizator`
--
ALTER TABLE `utilizator`
  ADD PRIMARY KEY (`Id_Utilizator`),
  ADD UNIQUE KEY `Username` (`Username`),
  ADD UNIQUE KEY `Email` (`Email`),
  ADD UNIQUE KEY `Id_Angajat` (`Id_Angajat`),
  ADD KEY `fk_utilizator_rol` (`Id_Rol`);

--
-- Indexes for table `valuta`
--
ALTER TABLE `valuta`
  ADD PRIMARY KEY (`Id_Valuta`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `alimentare_seif`
--
ALTER TABLE `alimentare_seif`
  MODIFY `Id_Alimentare` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `angajat`
--
ALTER TABLE `angajat`
  MODIFY `Id_Angajat` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `cerere_transfer_bani_sucursale`
--
ALTER TABLE `cerere_transfer_bani_sucursale`
  MODIFY `Id_Cerere` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `client`
--
ALTER TABLE `client`
  MODIFY `Id_Client` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `curs_valutar`
--
ALTER TABLE `curs_valutar`
  MODIFY `Id_Curs` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `detalii_tranzactie`
--
ALTER TABLE `detalii_tranzactie`
  MODIFY `Id_Detalii` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `discount`
--
ALTER TABLE `discount`
  MODIFY `Id_Discount` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `ghiseu`
--
ALTER TABLE `ghiseu`
  MODIFY `Id_Ghiseu` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `rol`
--
ALTER TABLE `rol`
  MODIFY `Id_Rol` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `sold_ghiseu`
--
ALTER TABLE `sold_ghiseu`
  MODIFY `Id_Sold` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `sucursala`
--
ALTER TABLE `sucursala`
  MODIFY `Id_Sucursala` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `tranzactie`
--
ALTER TABLE `tranzactie`
  MODIFY `Id_Tranzactie` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `utilizator`
--
ALTER TABLE `utilizator`
  MODIFY `Id_Utilizator` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `valuta`
--
ALTER TABLE `valuta`
  MODIFY `Id_Valuta` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `alimentare_seif`
--
ALTER TABLE `alimentare_seif`
  ADD CONSTRAINT `alimentare_seif_ibfk_1` FOREIGN KEY (`Id_Ghiseu`) REFERENCES `ghiseu` (`Id_Ghiseu`),
  ADD CONSTRAINT `alimentare_seif_ibfk_2` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`),
  ADD CONSTRAINT `alimentare_seif_ibfk_3` FOREIGN KEY (`Id_Angajat`) REFERENCES `angajat` (`Id_Angajat`);

--
-- Constraints for table `angajat`
--
ALTER TABLE `angajat`
  ADD CONSTRAINT `angajat_ibfk_1` FOREIGN KEY (`Id_Ghiseu`) REFERENCES `ghiseu` (`Id_Ghiseu`);

--
-- Constraints for table `cerere_transfer_bani_sucursale`
--
ALTER TABLE `cerere_transfer_bani_sucursale`
  ADD CONSTRAINT `cerere_transfer_bani_sucursale_ibfk_1` FOREIGN KEY (`Id_Sucursala_Sursa`) REFERENCES `sucursala` (`Id_Sucursala`),
  ADD CONSTRAINT `cerere_transfer_bani_sucursale_ibfk_2` FOREIGN KEY (`Id_Sucursala_Destinatie`) REFERENCES `sucursala` (`Id_Sucursala`),
  ADD CONSTRAINT `cerere_transfer_bani_sucursale_ibfk_3` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`),
  ADD CONSTRAINT `cerere_transfer_bani_sucursale_ibfk_4` FOREIGN KEY (`Id_Angajat_Solicitant`) REFERENCES `angajat` (`Id_Angajat`);

--
-- Constraints for table `curs_valutar`
--
ALTER TABLE `curs_valutar`
  ADD CONSTRAINT `curs_valutar_ibfk_1` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`),
  ADD CONSTRAINT `curs_valutar_ibfk_2` FOREIGN KEY (`Id_Angajat`) REFERENCES `angajat` (`Id_Angajat`);

--
-- Constraints for table `detalii_tranzactie`
--
ALTER TABLE `detalii_tranzactie`
  ADD CONSTRAINT `detalii_tranzactie_ibfk_1` FOREIGN KEY (`Id_Tranzactie`) REFERENCES `tranzactie` (`Id_Tranzactie`),
  ADD CONSTRAINT `detalii_tranzactie_ibfk_2` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`);

--
-- Constraints for table `discount`
--
ALTER TABLE `discount`
  ADD CONSTRAINT `discount_ibfk_1` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`),
  ADD CONSTRAINT `discount_ibfk_2` FOREIGN KEY (`Id_Angajat`) REFERENCES `angajat` (`Id_Angajat`);

--
-- Constraints for table `ghiseu`
--
ALTER TABLE `ghiseu`
  ADD CONSTRAINT `ghiseu_ibfk_1` FOREIGN KEY (`Id_Sucursala`) REFERENCES `sucursala` (`Id_Sucursala`);

--
-- Constraints for table `sold_ghiseu`
--
ALTER TABLE `sold_ghiseu`
  ADD CONSTRAINT `sold_ghiseu_ibfk_1` FOREIGN KEY (`Id_Ghiseu`) REFERENCES `ghiseu` (`Id_Ghiseu`),
  ADD CONSTRAINT `sold_ghiseu_ibfk_2` FOREIGN KEY (`Id_Valuta`) REFERENCES `valuta` (`Id_Valuta`);

--
-- Constraints for table `tranzactie`
--
ALTER TABLE `tranzactie`
  ADD CONSTRAINT `tranzactie_ibfk_1` FOREIGN KEY (`Id_Client`) REFERENCES `client` (`Id_Client`),
  ADD CONSTRAINT `tranzactie_ibfk_2` FOREIGN KEY (`Id_Angajat`) REFERENCES `angajat` (`Id_Angajat`),
  ADD CONSTRAINT `tranzactie_ibfk_3` FOREIGN KEY (`Id_Ghiseu`) REFERENCES `ghiseu` (`Id_Ghiseu`);

--
-- Constraints for table `utilizator`
--
ALTER TABLE `utilizator`
  ADD CONSTRAINT `fk_utilizator_angajat` FOREIGN KEY (`Id_Angajat`) REFERENCES `angajat` (`Id_Angajat`),
  ADD CONSTRAINT `fk_utilizator_rol` FOREIGN KEY (`Id_Rol`) REFERENCES `rol` (`Id_Rol`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
