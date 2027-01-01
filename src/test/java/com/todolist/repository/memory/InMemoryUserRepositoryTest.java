package com.todolist.repository.memory;

import com.todolist.repository.UserRepository;
import com.todolist.repository.UserRepositoryContract;

class InMemoryUserRepositoryTest extends UserRepositoryContract {

    @Override
    protected UserRepository createRepository() {
        return new InMemoryUserRepository();
    }
}
