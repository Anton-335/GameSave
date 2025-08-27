import java.io.File;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Main {
    public static void main(String[] args) {

        String savegamesPath = "C:/Users/user/Desktop/GameSave/savegames/";
        // String savegamesPath = "/Users/admin/Games/savegames/";

        // Создаем три экземпляра GameProgress
        GameProgress progress1 = new GameProgress(100, 3, 5, 1250.5);
        GameProgress progress2 = new GameProgress(85, 5, 8, 2450.2);
        GameProgress progress3 = new GameProgress(50, 2, 12, 3780.7);

        // Сохраняем прогресс в файлы
        List<String> savedFiles = new ArrayList<>();
        savedFiles.add(saveGame(savegamesPath + "save1.dat", progress1));
        savedFiles.add(saveGame(savegamesPath + "save2.dat", progress2));
        savedFiles.add(saveGame(savegamesPath + "save3.dat", progress3));

        // Удаляем null значения (если какие-то файлы не сохранились)
        savedFiles.removeIf(file -> file == null);

        // Архивируем файлы
        String zipPath = savegamesPath + "saves.zip";
        if (zipFiles(zipPath, savedFiles)) {
            System.out.println("Архивация прошла успешно!");

            // Удаляем оригинальные файлы
            deleteOriginalFiles(savedFiles);
        } else {
            System.out.println("Ошибка архивации!");
        }
    }

    // Метод для сохранения игры
    public static String saveGame(String filePath, GameProgress progress) {
        try (FileOutputStream fos = new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(progress);
            System.out.println("Сохранение создано: " + filePath);
            return filePath;

        } catch (IOException e) {
            System.err.println("Ошибка сохранения файла " + filePath + ": " + e.getMessage());
            return null;
        }
    }

    // Метод для архивации файлов
    public static boolean zipFiles(String zipPath, List<String> filesToZip) {
        try (FileOutputStream fos = new FileOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            for (String filePath : filesToZip) {
                File file = new File(filePath);
                if (file.exists()) {
                    try (FileInputStream fis = new FileInputStream(file)) {
                        ZipEntry zipEntry = new ZipEntry(file.getName());
                        zos.putNextEntry(zipEntry);

                        // Копируем данные из файла в архив
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = fis.read(buffer)) > 0) {
                            zos.write(buffer, 0, length);
                        }

                        zos.closeEntry();
                        System.out.println("Файл добавлен в архив: " + file.getName());
                    }
                } else {
                    System.out.println("Файл не найден: " + filePath);
                }
            }
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка архивации: " + e.getMessage());
            return false;
        }
    }

    // Метод для удаления оригинальных файлов
    public static void deleteOriginalFiles(List<String> filesToDelete) {
        for (String filePath : filesToDelete) {
            File file = new File(filePath);
            if (file.delete()) {
                System.out.println("Файл удален: " + filePath);
            } else {
                System.out.println("Не удалось удалить файл: " + filePath);
            }
        }
    }
}