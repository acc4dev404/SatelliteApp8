package ru.bmstu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс приложения для управления спутниковыми группировками.
 * <p> Запускает Spring Boot приложение, которое инициализирует контекст,
 * создает все необходимые бины. </p>
 */
@SpringBootApplication

public class Main {

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}