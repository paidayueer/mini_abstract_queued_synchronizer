package com.personnal.caijingjing.mini_abstract_queued_synchronizer;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicSafe {
	// atomicInteger : CAS+volatile
	static AtomicInteger count = new AtomicInteger(100);
	public static void main(String[] args) throws InterruptedException {
		Thread[] threads = new Thread[100];
		for (int i = 0; i < 100; i++) {
			threads[i] = (new Thread(()-> {
				count.decrementAndGet();
			},"Thread-"+i));
			threads[i].start();
		}
		// wait for all threads to finish !!
		for (Thread thread: threads){
			thread.join();
		}
		System.out.println(count);
	}
}
