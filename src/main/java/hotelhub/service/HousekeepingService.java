package hotelhub.service;

import hotelhub.exception.HousekeepingTaskNotFoundException;
import hotelhub.exception.RoomNotFoundException;
import hotelhub.housekeeping.HousekeepingTask;
import hotelhub.model.room.RoomStatus;
import hotelhub.repository.RoomRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Owns cleaning task creation, completion, and listing. */
public final class HousekeepingService {
    private final RoomRepository rooms;
    private final List<HousekeepingTask> tasks = new ArrayList<>();
    public HousekeepingService(RoomRepository rooms) { this.rooms = Objects.requireNonNull(rooms); }
    public void addTask(String roomNumber) {
        if (tasks.stream().noneMatch(t -> t.roomNumber().equals(roomNumber) && t.isPending())) tasks.add(new HousekeepingTask(roomNumber));
    }
    public void removePendingTask(String roomNumber) {
        tasks.removeIf(t -> t.roomNumber().equals(roomNumber) && t.isPending());
    }
    public void clean(String roomNumber) {
        HousekeepingTask task = tasks.stream().filter(t -> t.roomNumber().equals(roomNumber) && t.isPending()).findFirst()
                .orElseThrow(() -> new HousekeepingTaskNotFoundException("No housekeeping task for room " + roomNumber));
        task.complete();
        rooms.find(roomNumber).orElseThrow(() -> new RoomNotFoundException("Room not found: " + roomNumber)).changeStatus(RoomStatus.AVAILABLE);
    }
    public List<HousekeepingTask> tasks() { return tasks.stream().filter(HousekeepingTask::isPending).toList(); }
}
