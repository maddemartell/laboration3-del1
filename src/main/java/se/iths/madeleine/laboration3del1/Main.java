package se.iths.madeleine.laboration3del1;

import se.iths.madeleine.dbconnection.DatabaseManager;
import se.iths.madeleine.laboration3del1.exception.DataAccessException;
import se.iths.madeleine.laboration3del1.model.Person;

import java.sql.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static void savePerson(String firstName, String lastName, LocalDate dob, Double income) {

        String sql = """
                INSERT INTO person(first_name, last_name, dob, income) VALUES(?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setDate(3, Date.valueOf(dob));
            statement.setObject(4, income);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save person", e);
        }
    }

    private static List<Person> getAllPersons() {

        String sql = "SELECT * FROM person";

        List<Person> persons = new ArrayList<>();

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Integer id = rs.getObject("id", Integer.class);
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                LocalDate dob = rs.getObject("dob", LocalDate.class);
                Double income = rs.getObject("income", Double.class);

                Person person = new Person(id, firstName, lastName, dob, income);
                persons.add(person);
            }
            return persons;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DataAccessException("Could not retrieve persons", e);
        }
    }

    public static void showMenu() {
        IO.println("Choose alternative 1-3");
        IO.println("1. Insert person");
        IO.println("2. Show persons");
        IO.println("3. Exit");
    }

    public static void insertPerson() {
        int doy;
        int dom;
        int dod;
        LocalDate dob;
        String firstName = IO.readln("Write first name");
        if (firstName.isBlank()) {
            IO.println("You have to write something");
            return;
        }
        String lastName = IO.readln("Write last name");
        if (lastName.isBlank()) {
            IO.println("You have to write something");
            return;
        }
        String doyInput = IO.readln("Write year of birth in number");
        if (doyInput.isBlank()) {
            IO.println("You have to write something");
            return;
        }
        try {
            doy = Integer.parseInt(doyInput);
        } catch (NumberFormatException e) {
            IO.println("You have to write a number");
            return;
        }
        String domInput = IO.readln("Write month of birth in number");
        if (domInput.isBlank()) {
            IO.println("You have to write something");
            return;
        }
        try {
            dom = Integer.parseInt(domInput);
        } catch (NumberFormatException e) {
            IO.println("You have to write a number");
            return;
        }
        String dodInput = IO.readln("Write day of birth in number");
        if (dodInput.isBlank()) {
            IO.println("You have to write something");
            return;
        }
        try {
            dod = Integer.parseInt(dodInput);
        } catch (NumberFormatException e) {
            IO.println("You have to write a number");
            return;
        }
        try {
            dob = LocalDate.of(doy, dom, dod);
            if (dob.isAfter(LocalDate.now())) {
                IO.println("Date cannot be in the future");
                return;
            }
        } catch (DateTimeException e) {
            IO.println("Invalid date");
            return;
        }
        String incomeInput = IO.readln("Write income");
        Double income;
        if (incomeInput.isBlank()) {
            income = null;
        } else {
            try {
                income = Double.parseDouble(incomeInput);
                if (!Double.isFinite(income) || income < 0) {
                    IO.println("You didn´t choose a valid income");
                    return;
                }
            } catch (NumberFormatException e) {
                IO.println("It has to be a number");
                return;
            }
        }
        try {
            savePerson(firstName, lastName, dob, income);
            IO.println("Person successfully saved");
        } catch (DataAccessException e) {
            IO.println("Could not save person");
        }
    }

    static void main() {

//        savePerson("Anna", "Svensson", LocalDate.of(2000, 12, 12), 30000.0);
//        savePerson("Erik", "Andersson", LocalDate.of(1995, 12, 12), 30000.0);
//        savePerson("Emma", "Karlsson", LocalDate.of(1990, 12, 12), 40000.0);
//        IO.println(getAllPersons());

        boolean running = true;

        while (running) {
            showMenu();
            String menuChoice = IO.readln("Choose an alternative: ");

            switch (menuChoice) {
                case "1" -> insertPerson();
                case "2" -> {
                    List<Person> persons = getAllPersons();
                    if (persons.isEmpty()) {
                        IO.println("No persons saved");
                    } else {
                        for (Person person : persons) {
                            IO.println(person);
                        }
                    }
                }
                case "3" -> {
                    IO.println("Exiting the application");
                    running = false;
                }
                default -> IO.println("You did not choose an alternative 1-3");
            }
        }
    }
}
