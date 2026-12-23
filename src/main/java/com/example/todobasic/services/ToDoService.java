package com.example.todobasic.services;

import com.example.todobasic.dto.ToDodto;
import com.example.todobasic.entity.ToDo;
import com.example.todobasic.entity.User;
import com.example.todobasic.exceptions.ResourceNotFoundException;
import com.example.todobasic.repository.ToDoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ToDoService {

    private final ToDoRepository toDoRepository;
    private final UserService userService;

    public ToDoService(ToDoRepository toDoRepository, UserService userService) {
        this.toDoRepository = toDoRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Optional<ToDodto> findById(Long id) {
        return toDoRepository.findByIdAndUserId(id, currentUser().getId()).map(ToDodto::new);
    }

    @Transactional(readOnly = true)
    public List<ToDodto> findCurrentUserToDos() {
        return toDoRepository.findToDosByUserId(currentUser().getId());
    }

    public void save(ToDodto dto) {
        User user = currentUser();
        ToDo todo;
        if (dto.getId() == 0) {
            todo = new ToDo();
            todo.setUser(user);
        } else {
            todo = toDoRepository.findByIdAndUserId(dto.getId(), user.getId())
                    .orElseThrow(ResourceNotFoundException::new);
        }
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setTargetDate(dto.getTargetDate());
        todo.setStatus(dto.getStatus());
        toDoRepository.save(todo);
    }

    public void delete(Long id) {
        ToDo todo = toDoRepository.findByIdAndUserId(id, currentUser().getId())
                .orElseThrow(ResourceNotFoundException::new);
        toDoRepository.delete(todo);
    }

    private User currentUser() {
        return userService.getCurrentUser().flatMap(userService::getByUsername)
                .orElseThrow(ResourceNotFoundException::new);
    }
}
