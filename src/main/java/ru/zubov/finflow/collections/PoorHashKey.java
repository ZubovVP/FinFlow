package ru.zubov.finflow.collections;

record PoorHashKey(int id) {

    @Override
    public int hashCode() {
        return 1;
    }


}
