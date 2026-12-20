package system.utils;

import system.entity.User;
import java.io.*;
import java.util.*;

/**
 * 用户文件工具类（V5.1 加同步锁保证并发安全）
 */
public class FileUtil {
    private static final String PATH = "user.txt";

    public static synchronized List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        File f = new File(PATH);
        if (!f.exists()) {
            return list;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length == 4) {
                    User u = new User();
                    u.setUsername(d[0]);
                    u.setPassword(d[1]);
                    u.setRole(d[2]);
                    u.setRegisterTime(d[3]);
                    list.add(u);
                }
            }
        } catch (Exception e) {
            System.out.println("读取用户失败:" + e.getMessage());
        }
        return list;
    }

    public static synchronized void saveUser(User u) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(PATH, true))) {
            w.write(u.getUsername() + "," + u.getPassword() + ","
                    + u.getRole() + "," + u.getRegisterTime());
            w.newLine();
        } catch (Exception e) {
            System.out.println("保存用户失败:" + e.getMessage());
        }
    }
}