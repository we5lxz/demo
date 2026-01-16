package com.example.demo;

// Импорты библиотек
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args); // запускаем спрингбут
    }
}

// сервис 1: читает файл
@Service // делает этот класс спринг-бином, доступным для инъекции
class FileService {

    public String readFile(String path) { // метод для чтения файла по пути
        try {
            // читаем файл из resources с помощью classloader
            return Files.readString(Path.of(getClass().getClassLoader().getResource(path).toURI()));
        } catch (Exception e) { // если что-то пошло не так
            e.printStackTrace();
            return "что за урод писал этот код";
        }
    }
}

// сервис 2: считает частоту слов
@Service // делаем класс доступным для инъекции
class WordFrequencyService {

    public Map<String, Integer> countWords(String text) { // метод для подсчёта слов
        Map<String, Integer> map = new HashMap<>(); // создаём карту для хранения слов и количества их повторений
        // приводим весь текст к нижнему регистру, удаляем все знаки кроме букв и пробелов, разбиваем на слова
        String[] words = text.toLowerCase().replaceAll("[^a-zа-яё\\s]", "").split("\\s+");
        for (String w : words) { // проходим по каждому слову
            map.put(w, map.getOrDefault(w, 0) + 1); // увеличиваем счётчик слова
        }
        return map; // возвращаем карту со словами и их количеством
    }
}

// сервис 3: находит слово с мин/макс частотой
@Service // делаем доступным для инъекции
class WordStatsService {

    private final FileService fileService; // зависимость для чтения файла
    private final WordFrequencyService wordFreqService; // зависимость для подсчёта слов

    // конструктор с инъекцией зависимостей
    public WordStatsService(FileService fileService, WordFrequencyService wordFreqService) {
        this.fileService = fileService; // сохраняем ссылку на FileService
        this.wordFreqService = wordFreqService; // сохраняем ссылку на WordFrequencyService
    }

    public String getMinMaxWord() { // метод для поиска мин/макс слова
        String text = fileService.readFile("text.txt"); // читаем текст из resources
        Map<String, Integer> freq = wordFreqService.countWords(text); // считаем частоту слов

        if (freq.isEmpty()) return "файл пустой :("; // проверяем, есть ли слова

        // находим слово с минимальной частотой
        Optional<Map.Entry<String, Integer>> min = freq.entrySet().stream()
                .min(Map.Entry.comparingByValue());

        // находим слово с максимальной частотой
        Optional<Map.Entry<String, Integer>> max = freq.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        // возвращаем строку с мин и макс словами
        return "Min: " + min.get().getKey() + " (" + min.get().getValue() + "), " +
                "Max: " + max.get().getKey() + " (" + max.get().getValue() + ")";
    }
}

// контроллер 1: чтение файла
@RestController // говорит Spring, что это рест-контроллер
class FileController {

    private final FileService fileService; // зависимость FileService

    public FileController(FileService fileService) { // конструктор с инъекцией
        this.fileService = fileService;
    }

    @GetMapping("/read") // метод реагирует на GET-запрос /read
    public String read() {
        return fileService.readFile("text.txt"); // возвращает содержимое файла
    }
}

// контроллер 2: мин/макс слова
@RestController // REST-контроллер
class WordStatsController {

    private final WordStatsService statsService; // зависимость WordStatsService

    public WordStatsController(WordStatsService statsService) { // конструктор с инъекцией
        this.statsService = statsService;
    }

    @GetMapping("/stats") // GET-запрос на /stats
    public String stats() {
        return statsService.getMinMaxWord(); // возвращает слово с минимальной и максимальной частотой
    }
}
