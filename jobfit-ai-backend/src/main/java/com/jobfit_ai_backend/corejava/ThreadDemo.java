package com.jobfit_ai_backend.corejava;

public class ThreadDemo {

    static class ParseTask implements Runnable {
        private final String fileName;

        ParseTask(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public void run() {
            System.out.println("   " + Thread.currentThread().getName() + " parse kar raha: " + fileName);
        }
    }

    static class NamedThread extends Thread {
        NamedThread(String name) {
            super(name);
        }

        @Override
        public void run() {
            System.out.println("   " + getName() + " (Thread extend karke) chala");
        }
    }

    static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {

        // 1. main khud ek thread hai
        System.out.println("1: " + Thread.currentThread().getName());

        // 2. Runnable + start + join
        Thread t1 = new Thread(new ParseTask("monaz.pdf"), "worker-1");
        t1.start();
        t1.join();
        System.out.println("2: worker-1 khatam");

        // 3. Thread ko extend karke
        NamedThread t2 = new NamedThread("worker-2");
        t2.start();
        t2.join();
        System.out.println("3: worker-2 khatam");

        // 4. Lambda se (Runnable functional interface hai)
        Thread t3 = new Thread(
                () -> System.out.println("   " + Thread.currentThread().getName() + " lambda se chala"),
                "worker-3");
        t3.start();
        t3.join();
        System.out.println("4: worker-3 khatam");

        // 5. run() vs start()
        Runnable who = () -> System.out.println("   chala thread: " + Thread.currentThread().getName());
        new Thread(who, "worker-4").run();
        System.out.println("5: run() ne main par hi chalaya, naya thread nahi bana");
        Thread t5 = new Thread(who, "worker-5");
        t5.start();
        t5.join();
        System.out.println("5: start() se naya thread bana");

        // 6. Life cycle ke states
        Thread t6 = new Thread(() -> sleepQuietly(300), "worker-6");
        System.out.println("6: start se pehle   " + t6.getState());
        t6.start();
        sleepQuietly(100);
        System.out.println("6: sleep ke dauran  " + t6.getState());
        t6.join();
        System.out.println("6: khatam ke baad   " + t6.getState());

        // 7. Sequential vs parallel
        Runnable slow = () -> sleepQuietly(300);

        long seqStart = System.currentTimeMillis();
        slow.run();
        slow.run();
        slow.run();
        long seq = System.currentTimeMillis() - seqStart;

        long parStart = System.currentTimeMillis();
        Thread a = new Thread(slow);
        Thread b = new Thread(slow);
        Thread c = new Thread(slow);
        a.start();
        b.start();
        c.start();
        a.join();
        b.join();
        c.join();
        long par = System.currentTimeMillis() - parStart;
        System.out.println("7: parallel tez nikla -> " + (par < seq));

        // 8. Thread ke andar error, main par asar nahi
        Thread bad = new Thread(() -> {
            throw new IllegalStateException("thread ke andar error");
        }, "worker-8");
        bad.setUncaughtExceptionHandler((th, ex) ->
                System.out.println("8: " + th.getName() + " mein error pakda -> " + ex.getMessage()));
        bad.start();
        bad.join();
        System.out.println("8: main chalta raha");

        // 9. Ek thread do baar start nahi hota
        Thread once = new Thread(() -> { });
        once.start();
        once.join();
        try {
            once.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("9: IllegalThreadStateException (thread dobara start nahi hota)");
        }
    }
}