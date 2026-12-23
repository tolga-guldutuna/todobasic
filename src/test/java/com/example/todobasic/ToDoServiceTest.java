package com.example.todobasic;

import com.example.todobasic.dto.ToDodto;
import com.example.todobasic.entity.ToDo;
import com.example.todobasic.entity.User;
import com.example.todobasic.exceptions.ResourceNotFoundException;
import com.example.todobasic.repository.ToDoRepository;
import com.example.todobasic.services.ToDoService;
import com.example.todobasic.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ToDoServiceTest {
    private final ToDoRepository repository = mock(ToDoRepository.class);
    private final UserService users = mock(UserService.class);
    private final ToDoService service = new ToDoService(repository, users);
    private final User owner = new User();

    @BeforeEach
    void authenticateOwner() {
        owner.setId(7L);
        owner.setUsername("owner");
        when(users.getCurrentUser()).thenReturn(Optional.of("owner"));
        when(users.getByUsername("owner")).thenReturn(Optional.of(owner));
    }

    @Test
    void createsTaskForAuthenticatedOwnerRegardlessOfSubmittedUsername() {
        var request = new ToDodto();
        request.setTitle("Review changes");
        request.setUsername("another-user");

        service.save(request);

        var saved = ArgumentCaptor.forClass(ToDo.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(owner);
        assertThat(saved.getValue().getTitle()).isEqualTo("Review changes");
    }

    @Test
    void rejectsUpdateWhenTaskDoesNotBelongToCurrentUser() {
        var request = new ToDodto();
        request.setId(42L);
        when(repository.findByIdAndUserId(42L, 7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.save(request)).isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findByIdAndUserId(42L, 7L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void rejectsDeleteWhenTaskDoesNotBelongToCurrentUser() {
        when(repository.findByIdAndUserId(42L, 7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(42L)).isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findByIdAndUserId(42L, 7L);
        verifyNoMoreInteractions(repository);
    }
}
