package com.todolist.repository.memory;

import com.todolist.repository.TaskListRepository;
import com.todolist.repository.TaskListRepositoryContract;

class InMemoryTaskListRepositoryTest extends TaskListRepositoryContract {

    @Override
    protected TaskListRepository createRepository() {
        return new InMemoryTaskListRepository();
    }
}
