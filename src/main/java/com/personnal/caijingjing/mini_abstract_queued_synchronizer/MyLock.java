package com.personnal.caijingjing.mini_abstract_queued_synchronizer;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;
// 锁的机制： 状态（atomic）、等待队列（concurrentLinkedQueue<Thread>）、 ower
public class MyLock {
	private ConcurrentLinkedQueue<Thread> waitedQueue = new ConcurrentLinkedQueue<>();
	private AtomicInteger state = new AtomicInteger(0);
	private volatile Thread owner;
	public void lock() {
		/**
		 * 公平锁
		 */
		// waitedQueue.add(Thread.currentThread());
		// // 判断当前线程是否是队列头部线程，并且尝试获取锁成功
		// while (true) {
		// 	 // 线程被唤醒后，继续尝试获取锁
		// 	if(waitedQueue.peek() == Thread.currentThread() && state.compareAndSet(true,false)) {
		// 		waitedQueue.poll();
		// 		owner = Thread.currentThread();
		// 		break;
		// 	}
		// 	LockSupport.park();
		// }
		/**
		 * 非公平锁
		 */
		Thread currentThread = Thread.currentThread();
		if (owner == currentThread) {
			System.out.println("当前线程已经持有锁了");
			state.incrementAndGet();
			return;
		}
		if(state.compareAndSet(0,1)) {
			owner = currentThread;
			return;
		}
		waitedQueue.add(currentThread);
		while (true) {
			LockSupport.park();
			if (waitedQueue.peek() == Thread.currentThread() && state.compareAndSet(0,1)) {
				waitedQueue.poll();
				owner = Thread.currentThread();
				break;
			}
		}
	}

	public void unlock() {
		if(owner != Thread.currentThread()) {
			throw new IllegalMonitorStateException();
		}
		state.decrementAndGet();
		if (state.get() == 0) {
			owner = null;
			LockSupport.unpark(waitedQueue.peek());
		}
	}
}
