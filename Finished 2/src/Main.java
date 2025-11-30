import dao.UserSeeder;

public class Main {
    public static void main(String[] args) {
        // ✅ Just seed users into your existing database
        UserSeeder.seedUsers();
        System.out.println("✅ User seeding complete!");
    }
}
