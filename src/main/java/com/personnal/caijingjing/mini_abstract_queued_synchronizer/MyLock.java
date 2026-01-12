package com.personnal.caijingjing.mini_abstract_queued_synchronizer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.LockSupport;

public class MyLock {
	private ConcurrentLinkedQueue<Thread> waitedQueue = new ConcurrentLinkedQueue<>();
	private AtomicBoolean state = new AtomicBoolean(true);
	private volatile Thread owner;
	public void lock() {
		Thread current = Thread.currentThread();
		// 入队一次
		waitedQueue.offer(current);
		for(;;) {
			if(waitedQueue.peek() == current && state.compareAndSet(true,false)) {
				// 把自己移除
				waitedQueue.remove(current);
				owner = current;
				return;
			}
			LockSupport.park();
		}
	}

	public void unlock() {
		if(owner == Thread.currentThread()) {
			owner = null;
			state.set(true);
			// 唤醒队头
			LockSupport.unpark(waitedQueue.peek());
		}
		else {
			System.out.println("未持有锁的线程想要开锁");
		}
	}
}
