package com.personnal.caijingjing.mini_abstract_queued_synchronizer;



import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
/*
* 用 volatile和 VarHandle 实现 Atomic
* */
public class MyAtomicInteger {
	private volatile int value;
	private static final VarHandle v;

	static {
		try {
			v = MethodHandles.lookup().findVarHandle(MyAtomicInteger.class,"value",int.class);
		} catch (NoSuchFieldException e) {
			throw new RuntimeException(e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}

	public MyAtomicInteger(int initialValue) {
		this.value = initialValue;
	}
	public void decrement() {
		int oldValue;
		do{
			oldValue = (int) v.getVolatile(this);
		}
		while (!v.compareAndSet(this,oldValue,oldValue-1));
	}
	@Override
	public String toString() {
		return String.valueOf(value);
	}

}
