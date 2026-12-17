// package com.koda.kodaweekly9.storage.service;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.Mockito.when;

// import java.io.IOException;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.util.UUID;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.junit.jupiter.api.io.TempDir;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import com.koda.kodaweekly9.storage.config.FileStorageProperties;
// import com.koda.kodaweekly9.storage.services.LocalFileStorageService;

// @ExtendWith(MockitoExtension.class)
// class LocalFileStorageServiceTest {
    
//     @TempDir
//     Path tempDir;

//     @Mock
//     FileStorageProperties properties;

//     private LocalFileStorageService storageService;
//     private Path storageDirectory;

//     @BeforeEach
//     void setUp() throws IOException{
//         storageDirectory = tempDir.resolve("storage");
//         Files.createDirectories(storageDirectory);

//         when(properties.rootDirectory()).thenReturn(storageDirectory.toString());
//         storageService = new LocalFileStorageService(properties);
//     }

//     @Test
//     void shouldSaveFileSuccessfully() throws IOException {
//         UUID fileId = UUID.randomUUID();

//         Path source = tempDir.resolve("test.txt");
//         Files.writeString(source, "Hello Storage");

//         storageService.store(fileId, source);
//         Path storedFile = storageDirectory.resolve(fileId.toString());

//         assertTrue(Files.exists(storedFile));
//         assertEquals("Hello Storage", Files.readString(storedFile));
//     }

//     @Test
//     void load_shouldThrowIOExceptionWhenFileDoesNotExist() {
//         UUID fileId = UUID.randomUUID();

//         assertThrows(
//                 IOException.class,
//                 () -> storageService.load(fileId)
//         );
//     }
// }
