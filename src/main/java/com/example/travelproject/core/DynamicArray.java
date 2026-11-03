package com.example.travelproject.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// my own dynamic array, used in DataManager instead of ArrayList
public class DynamicArray<T> implements Iterable<T> {
    private Object[] arr;
    private int size;

    public DynamicArray() {
        arr = new Object[4];
        size = 0;
    }

    // makes DynamicArray from list that jackson returns
    public static <T> DynamicArray<T> fromList(List<T> list) {
        DynamicArray<T> result = new DynamicArray<>();
        for (T item : list) { // O(n)
            result.add(item);
        }
        return result;
    }

    // doubles the size of array, O(n) because we copy everything
    private void growSize() {
        Object[] temp = new Object[arr.length * 2];
        for (int i = 0; i < size; i++) {
            temp[i] = arr[i];
        }
        arr = temp;
    }

    /*
    IMPROVEMENT 4 (space)
    first version only had growSize. if we add 1000 bookings and then delete 990 of them the
    array still has 1024 places, so memory depends on the biggest size ever, not the real size.
    shrinkSize makes the array 2 times smaller when only 1/4 is used, so memory is O(n) of the
    current size. I use 1/4 and not 1/2 so it doesn't grow and shrink again and again when
    we add and remove one element near the border.
    O(n) time because we copy the elements
    */
    private void shrinkSize() {
        if (arr.length > 4 && size <= arr.length / 4) {
            Object[] temp = new Object[arr.length / 2];
            for (int i = 0; i < size; i++) {
                temp[i] = arr[i];
            }
            arr = temp;
        }
    }

    // O(1) usually, O(n) only when array is full and we call growSize
    public void add(T item) {
        if (size == arr.length) {
            growSize();
        }
        arr[size] = item;
        size++;
    }

    // O(n) because we move elements to the right
    public void addAt(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("wrong index " + index);
        }
        if (size == arr.length) {
            growSize();
        }
        for (int i = size; i > index; i--) {
            arr[i] = arr[i - 1];
        }
        arr[index] = item;
        size++;
    }

    // O(n) because we move elements to the left
    public T removeFrom(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("wrong index " + index);
        }
        T removed = get(index);
        for (int i = index; i < size - 1; i++) {
            arr[i] = arr[i + 1];
        }
        arr[size - 1] = null;
        size--;
        shrinkSize();
        return removed;
    }

    // O(n), first find the element then remove it
    public boolean remove(T item) {
        for (int i = 0; i < size; i++) {
            if (arr[i].equals(item)) {
                removeFrom(i);
                return true;
            }
        }
        return false;
    }

    // O(1)
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("wrong index " + index);
        }
        return (T) arr[index];
    }

    // O(1)
    public void set(int index, T item) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("wrong index " + index);
        }
        arr[index] = item;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return arr.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // jackson can only save normal List so we convert, O(n)
    public List<T> toList() {
        List<T> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(get(i));
        }
        return list;
    }

    // so we can use for-each loops
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            int i = 0;

            public boolean hasNext() {
                return i < size;
            }

            public T next() {
                return get(i++);
            }
        };
    }

    /*
    TIME COMPLEXITY
    n = number of elements in the array
    - get, set, size, isEmpty: O(1), we just use the index of the array
    - add: O(1) most of the time. when array is full growSize copies all n elements so it is O(n),
      but it doubles the size so it happens rarely (after 4, 8, 16, 32... adds), so on average add is O(1)
    - growSize, shrinkSize: O(n), one loop that copies all elements to new array
    - addAt: O(n), the loop moves all elements after index one step right. worst case index = 0
    - removeFrom: O(n), the loop moves elements one step left
    - remove: O(n), we search for the element and then removeFrom moves the rest,
      together it is still n steps
    - toList, fromList: O(n), one loop over all elements
    - iterating with for-each: O(n)

    SPACE COMPLEXITY
    - the array itself is O(n). capacity is never more than 4 times the size because of shrinkSize
      (without shrinkSize the array would stay big even after deleting almost everything)
    - get, set, add, addAt, removeFrom, remove: O(1) extra space, only some int variables
    - growSize, shrinkSize: O(n) extra, they create a new array and copy into it
    - toList, fromList: O(n) extra, they make a new list with all elements
    */
}
