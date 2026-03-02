package com.personnal.caijingjing.mini_abstract_queued_synchronizer;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
// 锁的机制： 状态（atomic）、等待队列（concurrentLinkedQueue<Thread>）、 ower
public class MyLock {
	// private ConcurrentLinkedQueue<Thread> waitedQueue = new ConcurrentLinkedQueue<>();
	AtomicReference<Node> head = new AtomicReference<>(null);
	AtomicReference<Node> tail = new AtomicReference<>(null);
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

		Node node = new Node();
		node.thread = currentThread;
		if(state.compareAndSet(0,1)) {
			owner = currentThread;
			return;
		}
		// 没抢到锁，加入队尾
		while (true) {
			// 队头为空
			if (head.compareAndSet(null, node)) {
				tail.set(node);
				break;
			}
			// 队头不为空，加入队尾
			Node currentTail = tail.get();
			if (tail.compareAndSet(currentTail, node)) {
				if (currentTail != null) {
					currentTail.next = node;
					node.prev = currentTail;
				}
				else {
					head.set(node);
				}
				break;
			}
		}

		while (true) {
			LockSupport.park();
			if (head.get().thread == Thread.currentThread() && state.compareAndSet(0,1)) {
				owner = Thread.currentThread();
				if (head.get() != tail.get()) {
					head.set(head.get().next);
				}else {
					head.set(null);
					tail.set(null);
				}
				break;
			}
		}
	}

	public void unlock() {
		if(owner != Thread.currentThread()) {
			throw new IllegalMonitorStateException();
		}
		if (state.get() == 1) {
			owner = null;
			state.decrementAndGet();
			if (head.get() != null) {
				LockSupport.unpark(head.get().thread);
			}
		}
		else {
			state.decrementAndGet();
		}
	}

	class Node {
		Thread thread;
		Node next;
		Node prev;
	}
}
