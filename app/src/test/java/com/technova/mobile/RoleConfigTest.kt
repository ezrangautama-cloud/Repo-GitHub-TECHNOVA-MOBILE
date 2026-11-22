package com.technova.mobile

import com.technova.mobile.data.model.UserRole
import com.technova.mobile.data.model.UserSession
import com.technova.mobile.utils.RoleConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleConfigTest {

    @Test
    fun determineRole_registeredAdminEmails_returnsAdmin() {
        assertEquals(UserRole.ADMIN, RoleConfig.determineRole("admin@technova.id"))
        assertEquals(UserRole.ADMIN, RoleConfig.determineRole("ezra.admin@technova.id"))
        assertEquals(UserRole.ADMIN, RoleConfig.determineRole("ADMIN@TECHNOVA.ID"))
    }

    @Test
    fun determineRole_adminDomainSuffix_returnsAdmin() {
        assertEquals(UserRole.ADMIN, RoleConfig.determineRole("custom.lead@admin.technova.id"))
    }

    @Test
    fun determineRole_regularUsers_returnsUser() {
        assertEquals(UserRole.USER, RoleConfig.determineRole("user@gmail.com"))
        assertEquals(UserRole.USER, RoleConfig.determineRole("mahasiswa@ugm.ac.id"))
        assertEquals(UserRole.USER, RoleConfig.determineRole(""))
        assertEquals(UserRole.USER, RoleConfig.determineRole(null))
    }

    @Test
    fun userSession_isAdminHelper_worksCorrectly() {
        val adminSession = UserSession("uid1", "admin@technova.id", UserRole.ADMIN, true)
        val userSession = UserSession("uid2", "user@gmail.com", UserRole.USER, false)

        assertTrue(adminSession.isAdmin)
        assertFalse(userSession.isAdmin)
    }
}
