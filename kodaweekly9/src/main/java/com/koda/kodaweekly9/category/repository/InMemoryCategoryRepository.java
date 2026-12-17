// package com.koda.kodaweekly9.category.repository;

// import java.util.List;
// import java.util.Map;
// import java.util.Optional;
// import java.util.concurrent.ConcurrentNavigableMap;
// import java.util.concurrent.ConcurrentSkipListMap;
// import java.util.concurrent.atomic.AtomicLong;


// import org.springframework.stereotype.Repository;

// import com.koda.kodaweekly9.category.models.Category;
// import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;

// import lombok.extern.slf4j.Slf4j;

// @Repository
// @Slf4j
// public class InMemoryCategoryRepository implements CategoryRepository {
//     // private final Logger log = LoggerFactory.getLogger(InMemoryCategoryRepository.class);

//     private final ConcurrentNavigableMap<Long, Category> categories = new ConcurrentSkipListMap<>(
//         Map.of(
//             1L, new Category(1L, "Bug")
//         )
//     );

//     private final AtomicLong lastId = new AtomicLong(categories.lastKey());

//     @Override
//     public List<Category> getAll() {
//         return categories.values().stream().toList();
//     }

//     @Override
//     public Optional<Category> findById(long id) {
//         return Optional.ofNullable(categories.get(id));
//     }

//     @Override
//     public List<Category> findAfter(long afterId, int limit) {
//         if(afterId < 0 || limit < 1 || limit > 100){
//             throw new InvalidRequestException("Invalid Pagination Parameter");
//         }

//         return categories.tailMap(afterId, false)
//                             .values()
//                             .stream()
//                             .limit(limit)
//                             .toList();
//     }

//     @Override
//     public Category create(String categoryName) {
//         long id = lastId.incrementAndGet();
//         Category category = new Category(id, categoryName);
//         categories.put(id, category);
//         return category;
//     }

//     @Override
//     public Optional<Category> update(Category category) {
//         Category existing = categories.replace(category.id(), category);

//         return existing == null
//                 ? Optional.empty()
//                 : Optional.of(category);
//     }

//     @Override
//     public boolean deleteById(long id) {
//         return categories.remove(id) != null;
//     }


// }
