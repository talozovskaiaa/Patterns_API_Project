package ru.netology.delivery.data;

import com.github.javafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

public class DataGenerator {

    private DataGenerator() {
    }

    public static String generateDate(int shift) {
        return LocalDate.now()
                .plusDays(shift)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    public static String generateCity() {
        String[] cities = {
                "Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань",
                "Нижний Новгород", "Челябинск", "Самара", "Омск", "Ростов-на-Дону"
        };
        Random random = new Random();
        return cities[random.nextInt(cities.length)];
    }

    public static String generateName(String locale) {
        Faker faker = new Faker(new Locale(locale));
        return faker.name().lastName() + " " + faker.name().firstName();
    }

    public static String generatePhone(String locale) {
        Faker faker = new Faker(new Locale(locale));
        return faker.numerify("+79#########");
    }

    public static class Registration {
        private Registration() {
        }

        public static UserInfo generateUser(String locale) {
            return new UserInfo(
                    generateCity(),
                    generateName(locale),
                    generatePhone(locale)
            );
        }

        // Вложенный класс для пользователя API
        public static class ApiUser {
            private String login;
            private String password;
            private String status;

            public ApiUser(String login, String password, String status) {
                this.login = login;
                this.password = password;
                this.status = status;
            }

            public String getLogin() {
                return login;
            }

            public String getPassword() {
                return password;
            }

            public String getStatus() {
                return status;
            }
        }

        // Метод для генерации пользователя API
        public static ApiUser getRegisteredUser(String status) {
            return new ApiUser(
                    generateLogin(),
                    generatePassword(),
                    generateStatus(status)
            );
        }

        public static String generatePassword() {
            Faker faker = new Faker();
            return faker.internet().password();
        }

        public static String generateLogin() {
            Faker faker = new Faker();
            return faker.name().username();
        }

        public static String generateStatus(String status) {
            return status;
        }
    }

    public static class UserInfo {
        private final String city;
        private final String name;
        private final String phone;

        public UserInfo(String city, String name, String phone) {
            this.city = city;
            this.name = name;
            this.phone = phone;
        }

        public String getCity() {
            return city;
        }

        public String getName() {
            return name;
        }

        public String getPhone() {
            return phone;
        }
    }
}