    package com.example.inventory_ms_api.service;

    import com.example.inventory_ms_api.dto.CreateItemRequest;
    import com.example.inventory_ms_api.dto.ItemResponse;
    import com.example.inventory_ms_api.dto.UpdateItemRequest;
    import com.example.inventory_ms_api.exception.DuplicateValueException;
    import com.example.inventory_ms_api.exception.ItemAlreadyExistException;
    import com.example.inventory_ms_api.exception.ItemNotFoundException;
    import com.example.inventory_ms_api.model.Category;
    import com.example.inventory_ms_api.model.Item;
    import com.example.inventory_ms_api.repository.ItemRepository;
    import org.springframework.stereotype.Service;

    import java.util.List;
    import java.util.Optional;

    @Service
    public class ItemService {

        private ItemRepository itemRepository;

        public ItemService(ItemRepository itemRepository) {
            this.itemRepository = itemRepository;
        }

        public ItemResponse create (CreateItemRequest request){
            // is existed before ?
            if(itemRepository.existsByArNameIgnoreCase(request.arName())){
                throw new ItemAlreadyExistException("item already exist with arabic name: " + request.arName() ,"ArName");
            }
            if(itemRepository.existsByEnNameIgnoreCase(request.enName())){
                throw new ItemAlreadyExistException("item already exist with english name: " + request.enName(),"EnName");
            }
            if(request.barcode() != null && itemRepository.existsByBarcode(request.barcode())){
                throw new ItemAlreadyExistException("item already exist with barcode: " + request.barcode(),"Barcode");
            }

            // new Item
            Item item = new Item();

            item.setArName(request.arName());
            item.setEnName(request.enName());
            item.setBarcode(request.barcode());
            item.setQuantity(request.quantity());
            item.setCategory(request.category());

            return new ItemResponse(itemRepository.save(item));
        }

        public List<ItemResponse> findAll(){
            return itemRepository.findAll().stream().map(ItemResponse::new).toList();
        }

        public ItemResponse findById(Long id){
            return itemRepository.findById(id).map(ItemResponse::new).orElseThrow(()-> new ItemNotFoundException("No Item found with ID : " + id));
        }

        public List<ItemResponse> findByName(String name){
            List<Item> foundItems = itemRepository.findByArNameContainingIgnoreCaseOrEnNameContainingIgnoreCase(name,name);

            if(foundItems.isEmpty()){
                throw new ItemNotFoundException("No Items found for name : " + name);
            }

            return foundItems.stream().map(ItemResponse::new).toList();
        }

        public List<ItemResponse> findByCategory(Category category){
            List<Item> foundItems = itemRepository.findByCategory(category);

            if(foundItems.isEmpty()){
                throw new ItemNotFoundException("No Items found for category : " + category);
            }

            return foundItems.stream().map(ItemResponse::new).toList();
        }

        public ItemResponse findByBarcode(String barcode){
            if(barcode == null)throw new IllegalArgumentException("barcode is required");

            return itemRepository.findByBarcode(barcode).map(ItemResponse::new)
                    .orElseThrow(()-> new ItemNotFoundException("No Item found for barcode : " + barcode));
        }


        public ItemResponse update(Long id,UpdateItemRequest request){
            Item item = itemRepository.findById(id)
                    .orElseThrow(()-> new ItemNotFoundException("No Item found for id:" + id));
            // Check if name already Exist
            Optional<Item> isAlreadyExistByArName = itemRepository.findByArNameIgnoreCase(request.arName());
            Optional<Item> isAlreadyExistByEnName = itemRepository.findByEnNameIgnoreCase(request.enName());
            Optional<Item> isAlreadyExistByBarcode = itemRepository.findByBarcode(request.barcode());

            if(isAlreadyExistByArName.isPresent() && !(isAlreadyExistByArName.get().getId().equals(id))){
                throw new DuplicateValueException("ARABIC_NAME_DUPLICATED");
            }

            if(isAlreadyExistByEnName.isPresent() && !(isAlreadyExistByEnName.get().getId().equals(id))){
                throw new DuplicateValueException("ENGLISH_NAME_DUPLICATED");
            }

            if(isAlreadyExistByBarcode.isPresent() && !(isAlreadyExistByBarcode.get().getId().equals(id))){
                throw new DuplicateValueException("BARCODE_DUPLICATED");
            }



            request.mapUpdatedItem(item);

            Item updatedItem = itemRepository.save(item);

            return new ItemResponse(item);
        }
    }
