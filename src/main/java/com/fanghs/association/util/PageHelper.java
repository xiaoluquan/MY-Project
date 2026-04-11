package com.fanghs.association.util;

public class PageHelper {
    private static final ThreadLocal<Pagination> LOCAL_PAGE = new ThreadLocal();

    public PageHelper() {
    }

    public static long getTotal() {
        if (isPageable()) {
            return ((Pagination)LOCAL_PAGE.get()).getTotal();
        } else {
            throw new MybatisException("The current thread does not start paging. Please call before PageHelper.startPage");
        }
    }

    public static int offsetCurrent(int current, int size) {
        return current > 0 ? (current - 1) * size : 0;
    }

    public static int offsetCurrent(Pagination pagination) {
        return null == pagination ? 0 : offsetCurrent(pagination.getCurrent(), pagination.getSize());
    }

    public static long freeTotal() {
        long total = getTotal();
        remove();
        return total;
    }

    public static Pagination getPagination() {
        return (Pagination)LOCAL_PAGE.get();
    }

    public static void setPagination(Pagination page) {
        LOCAL_PAGE.set(page);
    }

    public static void startPage(int current, int size) {
        LOCAL_PAGE.set(new Pagination(current, size));
    }

    public static boolean isPageable() {
        return LOCAL_PAGE.get() != null;
    }

    public static void remove() {
        LOCAL_PAGE.remove();
    }
}
