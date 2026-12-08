package com.it342g02.groupname.thedownfallofusall.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.it342g02.groupname.thedownfallofusall.entity.ClassroomEntity;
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
class ClassroomServiceTest {
    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private ClassroomService classroomService;

    @Test
    void createsClassroomForExistingTeacher() {
        TeacherEntity teacher = new TeacherEntity("Teacher", "teacher@example.com", new byte[]{1}, new byte[]{2});
        when(classroomRepository.existsByOwner_Id(1)).thenReturn(false);
        when(teacherRepository.findById(1)).thenReturn(Optional.of(teacher));
        when(classroomRepository.save(org.mockito.ArgumentMatchers.any(ClassroomEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClassroomEntity classroom = classroomService.create(" Grade 1 ", 1, 1);

        assertEquals("Grade 1", classroom.getName());
        assertEquals(1, classroom.getGrade());
        assertEquals(teacher, classroom.getOwner());
    }

    @Test
    void enforcesOneClassroomPerTeacher() {
        when(classroomRepository.existsByOwner_Id(1)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> classroomService.create("Grade 1", 1, 1));
    }

    @Test
    void deletesClassroomWithoutStudents() {
        TeacherEntity teacher = new TeacherEntity("Ms. Cruz", "cruz@example.com", new byte[]{1}, new byte[]{2});
        when(classroomRepository.findById(1)).thenReturn(Optional.of(new ClassroomEntity("Grade 1", 1, teacher)));
        when(studentRepository.countByClassroom_Id(1)).thenReturn(0L);

        classroomService.delete(1);

        verify(classroomRepository).deleteById(1);
    }

    @Test
    void refusesToDeleteClassroomThatStillHasStudents() {
        TeacherEntity teacher = new TeacherEntity("Ms. Cruz", "cruz@example.com", new byte[]{1}, new byte[]{2});
        when(classroomRepository.findById(1)).thenReturn(Optional.of(new ClassroomEntity("Grade 1", 1, teacher)));
        when(studentRepository.countByClassroom_Id(1)).thenReturn(3L);

        ResourceInUseException error = assertThrows(ResourceInUseException.class, () -> classroomService.delete(1));

        assertTrue(error.getMessage().contains("3 students are still enrolled"));
        assertTrue(error.getMessage().contains("Ms. Cruz"));
        assertTrue(error.getMessage().contains("Remove the students first"));
        verify(classroomRepository, never()).deleteById(anyInt());
    }

    @Test
    void reportsMissingClassroomOnDelete() {
        when(classroomRepository.findById(9)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> classroomService.delete(9));
    }
}
