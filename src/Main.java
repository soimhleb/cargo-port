import java.util.Random;
import java.util.concurrent.Semaphore;

// Класс порта
class Seaport {
    private Semaphore berths; // количество причалов
    private int shipsInPort = 0;

    public Seaport(int count) {
        berths = new Semaphore(count);
    }

    // Занять причал
    public void dock(String name) {
        try {
            System.out.println(name + " ждёт причал...");
            berths.acquire();

            synchronized (this) {
                shipsInPort++;
                System.out.println(name + " пришвартовалось. В порту: " + shipsInPort);
            }

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Освободить причал
    public void undock(String name) {
        synchronized (this) {
            shipsInPort--;
            System.out.println(name + " ушло. Осталось: " + shipsInPort);
        }

        berths.release();
    }
}

// Класс судна
class Ship extends Thread {
    private Seaport port;
    private static Random random = new Random();

    public Ship(Seaport port, String name) {
        super(name);
        this.port = port;
    }

    @Override
    public void run() {
        try {
            // Подплываем к порту
            Thread.sleep(random.nextInt(2000));

            port.dock(getName());

            // Разгрузка
            int time = random.nextInt(3000) + 1000;
            System.out.println(getName() + " разгружается...");
            Thread.sleep(time);

            port.undock(getName());

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Главный класс
public class Main {
    public static void main(String[] args) {
        Seaport port = new Seaport(3);

        for (int i = 1; i <= 10; i++) {
            new Ship(port, "Судно_" + i).start();
        }

        System.out.println("Порт работает...");
    }
}