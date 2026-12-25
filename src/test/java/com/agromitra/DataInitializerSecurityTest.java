package com.agromitra;

import com.agromitra.config.DataInitializer;
import com.agromitra.entity.AdminUser;
import com.agromitra.repository.AdminUserRepository;
import com.agromitra.repository.CropGuidanceRepository;
import com.agromitra.repository.FertilizerRepository;
import com.agromitra.repository.PestControlRepository;
import com.agromitra.repository.TechniqueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DataInitializerSecurityTest {

    private DataInitializer buildInitializer(AdminUserRepository adminRepo, String username, String password) {
        FertilizerRepository fertRepo = mock(FertilizerRepository.class);
        PestControlRepository pestRepo = mock(PestControlRepository.class);
        TechniqueRepository techRepo = mock(TechniqueRepository.class);
        CropGuidanceRepository cropRepo = mock(CropGuidanceRepository.class);

        when(fertRepo.count()).thenReturn(1L);
        when(pestRepo.count()).thenReturn(1L);
        when(techRepo.count()).thenReturn(1L);
        when(cropRepo.count()).thenReturn(1L);

        DataInitializer init = new DataInitializer(
                adminRepo, fertRepo, pestRepo, techRepo, cropRepo, new BCryptPasswordEncoder());
        ReflectionTestUtils.setField(init, "adminUsername", username);
        ReflectionTestUtils.setField(init, "adminPassword", password);
        ReflectionTestUtils.setField(init, "adminFullName", "AgroMitra Administrator");
        return init;
    }

    @Test
    void failsSafelyWhenAdminTableEmptyAndCredentialsMissing() {
        AdminUserRepository adminRepo = mock(AdminUserRepository.class);
        when(adminRepo.count()).thenReturn(0L);

        DataInitializer init = buildInitializer(adminRepo, "", "");
        assertThrows(IllegalStateException.class, init::run);
        verify(adminRepo, never()).save(any(AdminUser.class));
    }

    @Test
    void failsSafelyWhenInitialPasswordTooShort() {
        AdminUserRepository adminRepo = mock(AdminUserRepository.class);
        when(adminRepo.count()).thenReturn(0L);

        DataInitializer init = buildInitializer(adminRepo, "admin", "short");
        assertThrows(IllegalStateException.class, init::run);
        verify(adminRepo, never()).save(any(AdminUser.class));
    }

    @Test
    void doesNotOverwriteExistingAdminAccount() {
        AdminUserRepository adminRepo = mock(AdminUserRepository.class);
        when(adminRepo.count()).thenReturn(1L);

        DataInitializer init = buildInitializer(adminRepo, "otheradmin", "AnotherStrong#Pass123");
        init.run();
        verify(adminRepo, never()).save(any(AdminUser.class));
    }
}
