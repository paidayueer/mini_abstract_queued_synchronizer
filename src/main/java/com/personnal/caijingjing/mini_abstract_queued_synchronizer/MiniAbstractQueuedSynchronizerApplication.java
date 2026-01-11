package com.personnal.caijingjing.mini_abstract_queued_synchronizer;


public class MiniAbstractQueuedSynchronizerApplication {

    // atomicInteger : CAS+volatile
    // cas 是native方法，没法用代码实现。
    static MyAtomicInteger count = new MyAtomicInteger(10000);
    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[10000];
        for (int i = 0; i < 10000; i++) {
            threads[i] = new Thread(()-> {
                    count.decrement();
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
