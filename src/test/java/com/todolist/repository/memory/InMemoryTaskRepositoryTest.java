package com.todolist.repository.memory;

import com.todolist.repository.TaskRepository;
import com.todolist.repository.TaskRepositoryContract;

class InMemoryTaskRepositoryTest extends TaskRepositoryContract {

    @Override
    protected TaskRepository createRepository() {
        return new InMemoryTaskRepository();
    }
}
