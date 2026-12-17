// package com.koda.kodaweekly9.category.service;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.never;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.verifyNoInteractions;
// import static org.mockito.Mockito.when;

// import java.util.List;
// import java.util.Optional;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import com.koda.kodaweekly9.category.dto.CategoryRequest;
// import com.koda.kodaweekly9.category.models.Category;
// import com.koda.kodaweekly9.category.repository.CategoryRepository;
// import com.koda.kodaweekly9.ticket.exception.DuplicateException;
// import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;

// @ExtendWith(MockitoExtension.class)
// class CategoryServiceTest {
//     @Mock
//     private CategoryRepository repository;
//     private CategoryService service;
//     private Category category;

//     @BeforeEach
//     void setUp() {
//         service = new CategoryService(repository);
//         category = new Category(1L, "Bug");
//     }


//     @Test
//     void shouldReturnAllCategories() {

//         when(repository.getAll()).thenReturn(List.of(category));
//         List<Category> result = service.getAll();

//         assertEquals(1, result.size());
//         assertEquals("Bug", result.get(0).categoryName());
//         verify(repository).getAll();
//     }

//     @Test
//     void shouldReturnCategoryById() {

//         when(repository.findById(1L)).thenReturn(Optional.of(category));
//         Optional<Category> result = service.findById(1L);

//         assertTrue(result.isPresent());
//         assertEquals(category, result.get());

//         verify(repository).findById(1L);
//     }

//     @Test
//     void shouldCreateCategory() {

//         CategoryRequest request = new CategoryRequest("Network");
//         Category created = new Category(2L, "Network");

//         when(repository.getAll()).thenReturn(List.of(category));
//         when(repository.create("Network")).thenReturn(created);

//         Category result = service.create(request);

//         assertEquals(created, result);

//         verify(repository).getAll();
//         verify(repository).create("Network");
//     }

//     @Test
//     void shouldUpdateCategory() {

//         CategoryRequest request = new CategoryRequest("Feature");
//         Category updated = new Category(1L, "Feature");

//         when(repository.findById(1L)).thenReturn(Optional.of(category));
//         when(repository.getAll()).thenReturn(List.of(category));
//         when(repository.update(any(Category.class))).thenReturn(Optional.of(updated));

//         Optional<Category> result = service.update(1L, request);

//         assertTrue(result.isPresent());
//         assertEquals("Feature", result.get().categoryName());

//         verify(repository).findById(1L);
//         verify(repository).getAll();
//         verify(repository).update(any(Category.class));
//     }

//     @Test
//     void shouldDeleteCategory() {

//         when(repository.deleteById(1L)).thenReturn(true);
//         boolean result = service.deleteById(1L);

//         assertTrue(result);
//         verify(repository).deleteById(1L);
//     }



//     @Test
//     void shouldThrowExceptionWhenFindByIdIsInvalid() {

//         assertThrows(
//                 InvalidRequestException.class,
//                 () -> service.findById(0L));

//         verifyNoInteractions(repository);
//     }

//     @Test
//     void shouldThrowExceptionWhenCreateRequestIsNull() {

//         assertThrows(
//                 InvalidRequestException.class,
//                 () -> service.create(null));

//         verifyNoInteractions(repository);
//     }

//     @Test
//     void shouldThrowExceptionWhenCategoryAlreadyExists() {

//         CategoryRequest request = new CategoryRequest("bug");

//         when(repository.getAll()).thenReturn(List.of(category));

//         assertThrows(
//                 DuplicateException.class,
//                 () -> service.create(request));

//         verify(repository).getAll();
//         verify(repository, never()).create(anyString());
//     }

//     @Test
//     void shouldReturnEmptyWhenUpdateCategoryNotFound() {

//         CategoryRequest request = new CategoryRequest("Feature");
//         when(repository.findById(999L)).thenReturn(Optional.empty());
//         Optional<Category> result = service.update(999L, request);

//         assertTrue(result.isEmpty());

//         verify(repository).findById(999L);
//         verify(repository, never()).update(any(Category.class));
//     }

//     @Test
//     void shouldThrowExceptionWhenUpdateCategoryNameAlreadyExists() {

//         Category anotherCategory = new Category(2L, "Feature");
//         CategoryRequest request = new CategoryRequest("Feature");

//         when(repository.findById(1L)).thenReturn(Optional.of(category));
//         when(repository.getAll()).thenReturn(List.of(category, anotherCategory));

//         assertThrows(
//                 DuplicateException.class,
//                 () -> service.update(1L, request));

//         verify(repository).findById(1L);
//         verify(repository).getAll();
//         verify(repository, never()).update(any(Category.class));
//     }

//     @Test
//     void shouldThrowExceptionWhenDeleteIdIsInvalid() {

//         assertThrows(
//                 InvalidRequestException.class,
//                 () -> service.deleteById(0L));

//         verifyNoInteractions(repository);
//     }
// }
