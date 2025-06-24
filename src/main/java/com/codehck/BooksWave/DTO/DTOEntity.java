package com.codehck.BooksWave.DTO;

public interface DTOEntity<T,I> { // T = this DTO, I = Entity
    T toDTO(I data);
    boolean validateData();
    I getPOSTEntity();
    I getPUTEntity(Integer id);
    boolean canPut(Integer id);
    I getSoftDeleteEntity(Integer id);
    T execute(I data);

}
