package com.it342g02.groupname.thedownfallofusall.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.it342g02.groupname.thedownfallofusall.entity.TeacherEntity;
import com.it342g02.groupname.thedownfallofusall.repository.ClassroomRepository;
import com.it342g02.groupname.thedownfallofusall.repository.StudentRepository;
import com.it342g02.groupname.thedownfallofusall.repository.TeacherRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {
    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private TeacherService teacherService;

    @Test
    void createsTeacherWithNormalizedEmailAndHashedPassword() {
        byte[] hash = {1, 2, 3};
        byte[] salt = {4, 5, 6};
        when(teacherRepository.existsByEmailIgnoreCase("teacher@example.com")).thenReturn(false);
        when(passwordHasher.hash("password123")).thenReturn(new PasswordHasher.HashedPassword(hash, salt));
        when(teacherRepository.save(org.mockito.ArgumentMatchers.any(TeacherEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TeacherEntity teacher = teacherService.create(" Teacher ", " Teacher@Example.com ", "password123");

        assertEquals("Teacher", teacher.getName());
        assertEquals("teacher@example.com", teacher.getEmail());
        assertNotEquals("password123", new String(teacher.getPasswordHash()));
        assertEquals(hash.length, teacher.getPasswordHash().length);
        assertEquals(salt.length, teacher.getPasswordSalt().length);
    }

    @Test
    void rejectsDuplicateTeacherEmail() {
        when(teacherRepository.existsByEmailIgnoreCase("teacher@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> teacherService.create("Teacher", "teacher@example.com", "password123"));
    }

    @Test
    void reportsMissingTeacher() {
        when(teacherRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> teacherService.findById(404));
    }

    private TeacherEntity teacher() {
        return new TeacherEntity("Ms. Cruz", "cruz@example.com", new byte[]{1}, new byte[]{2});
    }

    @Test
    void deletesTeacherWithoutClassroom() {
        when(teacherRepository.findById(1)).thenReturn(Optional.of(teacher()));
        when(classroomRepository.existsByOwner_Id(1)).thenReturn(false);

        teacherService.delete(1);

        verify(teacherRepository).deleteById(1);
    }

    @Test
    void refusesToDeleteTeacherWhoseClassroomHasStudents() {
        when(teacherRepository.findById(1)).thenReturn(Optional.of(teacher()));
        when(classroomRepository.existsByOwner_Id(1)).thenReturn(true);
        when(studentRepository.countByClassroom_Owner_Id(1)).thenReturn(4L);

        ResourceInUseException error = assertThrows(ResourceInUseException.class, () -> teacherService.delete(1));

        assertTrue(error.getMessage().contains("4 enrolled students"));
        assertTrue(error.getMessage().contains("Remove the students first"));
        verify(teacherRepository, never()).deleteById(anyInt());
    }

    @Test
    void refusesToDeleteTeacherWhoseClassroomIsEmpty() {
        when(teacherRepository.findById(1)).thenReturn(Optional.of(teacher()));
        when(classroomRepository.existsByOwner_Id(1)).thenReturn(true);
        when(studentRepository.countByClassroom_Owner_Id(1)).thenReturn(0L);

        ResourceInUseException error = assertThrows(ResourceInUseException.class, () -> teacherService.delete(1));

        assertTrue(error.getMessage().contains("Remove the classroom first"));
        verify(teacherRepository, never()).deleteById(anyInt());
    }
}
