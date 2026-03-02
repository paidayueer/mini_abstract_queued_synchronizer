package com.personnal.caijingjing.mini_abstract_queued_synchronizer;


import java.util.concurrent.locks.AbstractQueuedSynchronizer;

public class MiniAbstractQueuedSynchronizerApplication {

    // atomicInteger : CAS+volatile
    // cas 是native方法，没法用代码实现。
    static MyLock lock = new MyLock();
    static int count = 10;
    // AbstractQueuedSynchronizer
    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(()-> {
                // 没有拿到锁的线程 阻塞在 此处，所以就是一直在lock方法中等-- while + park（不忙等）
                 lock.lock();
                count--;
                // lock.lock();
                // count--;
                // lock.unlock();
                System.out.println(count);
                System.out.println(Thread.currentThread().getName());
                lock.unlock();
            },"Thread-"+i);
            threads[i].start();
        }
        for (Thread thread: threads) {
            thread.join();
        }
        // 为什么打印出来的count不是一个实例，而是一个int数据？
        System.out.println(count);
    }
}
