package com.it342g02.groupname.thedownfallofusall.service;

import com.it342g02.groupname.thedownfallofusall.entity.TeacherEntity;
import com.it342g02.groupname.thedownfallofusall.repository.ClassroomRepository;
import com.it342g02.groupname.thedownfallofusall.repository.StudentRepository;
import com.it342g02.groupname.thedownfallofusall.repository.TeacherRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final PasswordHasher passwordHasher;
    private final ClassroomRepository classroomRepository;
    private final StudentRepository studentRepository;

    public TeacherService(
            TeacherRepository teacherRepository,
            PasswordHasher passwordHasher,
            ClassroomRepository classroomRepository,
            StudentRepository studentRepository) {
        this.teacherRepository = teacherRepository;
        this.passwordHasher = passwordHasher;
        this.classroomRepository = classroomRepository;
        this.studentRepository = studentRepository;
    }

    public TeacherEntity create(String name, String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (teacherRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("A teacher with this email already exists.");
        }
        PasswordHasher.HashedPassword hashed = passwordHasher.hash(password);
        return teacherRepository.save(new TeacherEntity(name.trim(), normalizedEmail, hashed.hash(), hashed.salt()));
    }

    public List<TeacherEntity> findAll() {
        return teacherRepository.findAll();
    }

    public TeacherEntity findById(int id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", id));
    }

    @Transactional
    public TeacherEntity update(int id, String name, String email, String password) {
        TeacherEntity teacher = findById(id);
        String normalizedEmail = normalizeEmail(email);
        if (teacherRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("A teacher with this email already exists.");
        }
        teacher.setName(name.trim());
        teacher.setEmail(normalizedEmail);
        if (password != null) {
            PasswordHasher.HashedPassword hashed = passwordHasher.hash(password);
            teacher.setPasswordHash(hashed.hash());
            teacher.setPasswordSalt(hashed.salt());
        }
        return teacherRepository.save(teacher);
    }

    @Transactional
    public void delete(int id) {
        TeacherEntity teacher = findById(id);
        if (classroomRepository.existsByOwner_Id(id)) {
            long students = studentRepository.countByClassroom_Owner_Id(id);
            if (students > 0) {
                throw new ResourceInUseException("Cannot delete " + teacher.getName()
                        + ": this teacher is assigned to a classroom with " + students + " enrolled "
                        + (students == 1 ? "student" : "students")
                        + ". Remove the students first, then the classroom, then the teacher.");
            }
            throw new ResourceInUseException("Cannot delete " + teacher.getName()
                    + ": this teacher is still assigned to a classroom. Remove the classroom first, then the teacher.");
        }
        teacherRepository.deleteById(id);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
