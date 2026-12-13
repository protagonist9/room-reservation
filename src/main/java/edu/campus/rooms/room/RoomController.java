package edu.campus.rooms.room;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
class RoomController {

    private final RoomRepository rooms;

    RoomController(RoomRepository rooms) {
        this.rooms = rooms;
    }

    @GetMapping
    List<RoomView> list(@RequestParam(required = false) RoomCategory category) {
        List<Room> found = category == null
                ? rooms.findAllByOrderByNameAsc()
                : rooms.findByCategoryOrderByNameAsc(category);
        return found.stream().map(RoomView::from).toList();
    }
}
