package com.idea.springboot.smartjump.util;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiMember;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiModifierListOwner;
import com.intellij.psi.JavaPsiFacade;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.search.searches.AllClassesSearch;
import com.intellij.psi.search.searches.AnnotatedElementsSearch;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 在工程中查找带指定 Spring 注解的类与成员
 */
public final class SpringAnnotationQueryHelper {

    private SpringAnnotationQueryHelper() {
    }

    @NotNull
    public static Collection<PsiClass> findClassesWithAnnotation(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String annotationFqn) {
        PsiClass marker = resolveAnnotationClass(project, scope, annotationFqn);
        if (marker != null) {
            return AnnotatedElementsSearch.searchPsiClasses(marker, scope).findAll();
        }
        return findClassesWithAnnotationFallback(project, scope, annotationFqn);
    }

    @NotNull
    public static Collection<PsiMember> findMembersWithAnnotation(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String annotationFqn) {
        PsiClass marker = resolveAnnotationClass(project, scope, annotationFqn);
        if (marker != null) {
            return new ArrayList<PsiMember>(AnnotatedElementsSearch.searchPsiMembers(marker, scope).findAll());
        }
        return findMembersWithAnnotationFallback(project, scope, annotationFqn);
    }

    @NotNull
    private static Collection<PsiClass> findClassesWithAnnotationFallback(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String annotationFqn) {
        Set<PsiClass> results = new LinkedHashSet<PsiClass>();
        for (PsiClass psiClass : AllClassesSearch.search(scope, project).findAll()) {
            if (hasAnnotation(psiClass, annotationFqn)) {
                results.add(psiClass);
            }
        }
        return new ArrayList<PsiClass>(results);
    }

    @NotNull
    private static Collection<PsiMember> findMembersWithAnnotationFallback(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String annotationFqn) {
        Set<PsiMember> results = new LinkedHashSet<PsiMember>();
        for (PsiClass psiClass : AllClassesSearch.search(scope, project).findAll()) {
            for (PsiField field : psiClass.getAllFields()) {
                if (hasAnnotation(field, annotationFqn)) {
                    results.add(field);
                }
            }
            for (PsiMethod method : psiClass.getMethods()) {
                if (hasAnnotation(method, annotationFqn)) {
                    results.add(method);
                }
            }
        }
        return new ArrayList<PsiMember>(results);
    }

    public static boolean hasAnnotation(@NotNull PsiModifierListOwner owner, @NotNull String annotationFqn) {
        if (owner.getModifierList() == null) {
            return false;
        }
        if (owner.getModifierList().findAnnotation(annotationFqn) != null) {
            return true;
        }
        for (PsiAnnotation annotation : owner.getModifierList().getAnnotations()) {
            if (annotationFqn.equals(annotation.getQualifiedName())) {
                return true;
            }
        }
        return false;
    }

    @org.jetbrains.annotations.Nullable
    private static PsiClass resolveAnnotationClass(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String fqn) {
        JavaPsiFacade facade = JavaPsiFacade.getInstance(project);
        PsiClass marker = facade.findClass(fqn, GlobalSearchScope.allScope(project));
        if (marker != null) {
            return marker;
        }
        return facade.findClass(fqn, scope);
    }
}