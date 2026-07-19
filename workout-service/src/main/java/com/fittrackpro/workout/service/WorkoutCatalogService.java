package com.fittrackpro.workout.service;

import com.fittrackpro.workout.dto.WorkoutCatalogResponse;
import com.fittrackpro.workout.entity.WorkoutCatalogItem;
import com.fittrackpro.workout.repository.WorkoutCatalogItemRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class WorkoutCatalogService {

    private final WorkoutCatalogItemRepository workoutCatalogItemRepository;

    public WorkoutCatalogService(WorkoutCatalogItemRepository workoutCatalogItemRepository) {
        this.workoutCatalogItemRepository = workoutCatalogItemRepository;
    }

    @PostConstruct
    void seedWorkoutCatalog() {
        ensureDefaultWorkouts();
    }

    private void ensureDefaultWorkouts() {
        defaultWorkouts().forEach(item -> {
            if (!workoutCatalogItemRepository.existsByWorkoutNameIgnoreCase(item.getWorkoutName())) {
                workoutCatalogItemRepository.save(item);
            }
        });
    }

    public List<WorkoutCatalogResponse> catalog() {
        ensureDefaultWorkouts();
        return workoutCatalogItemRepository.findAllByOrderByCategoryAscWorkoutNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    private List<WorkoutCatalogItem> defaultWorkouts() {
        return List.of(
            item("Push-Ups", "Strength", "3 x 15", 40, "Beginner", "No"),
            item("Squats", "Strength", "4 x 12", 50, "Beginner", "No"),
            item("Lunges", "Strength", "3 x 12", 45, "Beginner", "No"),
            item("Crunches", "Core", "3 x 20", 35, "Beginner", "No"),
            item("Bicycle Crunches", "Core", "3 x 20", 40, "Beginner", "No"),
            item("Russian Twists", "Core", "3 x 20", 35, "Beginner", "No"),
            item("Deadlift", "Strength", "4 x 10", 90, "Advanced", "Yes"),
            item("Bench Press", "Strength", "4 x 10", 75, "Intermediate", "Yes"),
            item("Shoulder Press", "Strength", "3 x 12", 60, "Intermediate", "Yes"),
            item("Bicep Curls", "Strength", "3 x 15", 35, "Beginner", "Yes"),
            item("Tricep Dips", "Strength", "3 x 15", 40, "Beginner", "No"),
            item("Pull-Ups", "Strength", "3 x 10", 60, "Advanced", "Pull-Up Bar"),
            item("Lat Pulldown", "Strength", "4 x 12", 65, "Intermediate", "Gym Machine"),
            item("Leg Press", "Strength", "4 x 12", 80, "Intermediate", "Gym Machine"),
            item("Leg Raises", "Core", "3 x 15", 30, "Beginner", "No"),
            item("Glute Bridge", "Strength", "3 x 15", 35, "Beginner", "No"),
            item("Hip Thrust", "Strength", "4 x 12", 75, "Intermediate", "Bench/Weights"),
            item("Calf Raises", "Strength", "4 x 20", 30, "Beginner", "No"),
            item("Sumo Squats", "Strength", "4 x 12", 50, "Beginner", "No"),
            item("Wall Sit", "Strength", "3 x 45 sec", 30, "Beginner", "Wall"),
            item("Side Plank", "Core", "3 x 30 sec", 25, "Beginner", "No"),
            item("Flutter Kicks", "Core", "3 x 20", 35, "Beginner", "No"),
            item("Jump Squats", "Plyometric", "3 x 15", 60, "Intermediate", "No"),
            item("Bulgarian Split Squats", "Strength", "3 x 12", 70, "Advanced", "Bench"),
            item("Hammer Curls", "Strength", "3 x 15", 35, "Beginner", "Dumbbells"),
            item("Face Pulls", "Strength", "3 x 15", 40, "Intermediate", "Cable Machine"),
            item("Seated Row", "Strength", "4 x 12", 70, "Intermediate", "Machine"),
            item("Dumbbell Flyes", "Strength", "3 x 12", 60, "Intermediate", "Dumbbells"),
            item("Cycling", "Cardio", "Legs", 280, "Beginner", "Bicycle"),
            item("Running", "Cardio", "Full Body", 350, "Intermediate", "No"),
            item("Walking", "Cardio", "Full Body", 120, "Beginner", "No"),
            item("Skipping Rope", "Cardio", "Full Body", 350, "Intermediate", "Rope"),
            item("Swimming", "Cardio", "Full Body", 300, "Intermediate", "Pool"),
            item("Rowing", "Cardio", "Back, Arms", 250, "Intermediate", "Rowing Machine"),
            item("Stair Climbing", "Cardio", "Legs", 220, "Beginner", "Stairs"),
            item("Yoga", "Flexibility", "Full Body", 120, "Beginner", "Mat"),
            item("Pilates", "Flexibility", "Core", 140, "Beginner", "Mat"),
            item("Stretching", "Recovery", "Full Body", 60, "Beginner", "No"),
            item("Jumping Jacks", "Cardio", "Full Body", 120, "Beginner", "No"),
            item("Burpees", "HIIT", "Full Body", 180, "Advanced", "No"),
            item("Mountain Climbers", "HIIT", "Core, Legs", 140, "Intermediate", "No"),
            item("Battle Ropes", "HIIT", "Arms, Core", 220, "Advanced", "Battle Rope"),
            item("Kettlebell Swings", "HIIT", "Full Body", 180, "Intermediate", "Kettlebell"),
            item("Box Jumps", "Plyometric", "Legs", 150, "Intermediate", "Box"),
            item("High Knees", "Cardio", "Legs, Core", 130, "Beginner", "No"),
            item("Incline Walking", "Cardio", "Legs", 180, "Beginner", "Treadmill"),
            item("Treadmill Sprint", "HIIT", "Full Body", 300, "Advanced", "Treadmill"),
            item("Elliptical Trainer", "Cardio", "Full Body", 220, "Beginner", "Machine"),
            item("Zumba", "Dance Cardio", "Full Body", 250, "Beginner", "No"),
            item("Incline Push-Ups", "Strength", "Chest, Triceps", 35, "Beginner", "Bench"),
            item("Decline Push-Ups", "Strength", "Chest, Shoulders", 55, "Intermediate", "Bench"),
            item("Diamond Push-Ups", "Strength", "Triceps, Chest", 55, "Intermediate", "No"),
            item("Chest Press Machine", "Strength", "Chest", 70, "Beginner", "Machine"),
            item("Cable Fly", "Strength", "Chest", 55, "Intermediate", "Cable Machine"),
            item("Goblet Squat", "Strength", "Legs", 60, "Beginner", "Dumbbell"),
            item("Front Squat", "Strength", "Legs, Core", 90, "Advanced", "Barbell"),
            item("Romanian Deadlift", "Strength", "Hamstrings, Glutes", 85, "Intermediate", "Barbell"),
            item("Walking Lunges", "Strength", "Legs, Glutes", 70, "Intermediate", "Dumbbells"),
            item("Step-Ups", "Strength", "Legs, Glutes", 55, "Beginner", "Bench"),
            item("Hack Squat", "Strength", "Legs", 95, "Intermediate", "Machine"),
            item("Leg Extension", "Strength", "Quadriceps", 45, "Beginner", "Machine"),
            item("Hamstring Curl", "Strength", "Hamstrings", 45, "Beginner", "Machine"),
            item("Standing Calf Raise", "Strength", "Calves", 40, "Beginner", "Machine"),
            item("Arnold Press", "Strength", "Shoulders", 65, "Intermediate", "Dumbbells"),
            item("Lateral Raises", "Strength", "Shoulders", 35, "Beginner", "Dumbbells"),
            item("Front Raises", "Strength", "Shoulders", 35, "Beginner", "Dumbbells"),
            item("Rear Delt Fly", "Strength", "Shoulders, Upper Back", 40, "Intermediate", "Dumbbells"),
            item("Upright Row", "Strength", "Shoulders, Traps", 50, "Intermediate", "Barbell"),
            item("Shrugs", "Strength", "Traps", 45, "Beginner", "Dumbbells"),
            item("T-Bar Row", "Strength", "Back", 80, "Intermediate", "Machine"),
            item("Single-Arm Row", "Strength", "Back", 60, "Beginner", "Dumbbell"),
            item("Inverted Row", "Strength", "Back, Arms", 55, "Intermediate", "Bar"),
            item("Assisted Pull-Up", "Strength", "Back, Arms", 55, "Beginner", "Machine"),
            item("Chin-Ups", "Strength", "Back, Biceps", 65, "Advanced", "Pull-Up Bar"),
            item("Preacher Curl", "Strength", "Biceps", 35, "Intermediate", "Bench/Barbell"),
            item("Concentration Curl", "Strength", "Biceps", 30, "Beginner", "Dumbbell"),
            item("Cable Curl", "Strength", "Biceps", 35, "Beginner", "Cable Machine"),
            item("Skull Crushers", "Strength", "Triceps", 45, "Intermediate", "Barbell"),
            item("Tricep Pushdown", "Strength", "Triceps", 35, "Beginner", "Cable Machine"),
            item("Overhead Tricep Extension", "Strength", "Triceps", 40, "Beginner", "Dumbbell"),
            item("Plank", "Core", "Core", 25, "Beginner", "No"),
            item("Reverse Crunches", "Core", "Lower Abs", 35, "Beginner", "No"),
            item("V-Ups", "Core", "Core", 45, "Intermediate", "No"),
            item("Cable Woodchoppers", "Core", "Obliques", 45, "Intermediate", "Cable Machine"),
            item("Hanging Knee Raises", "Core", "Lower Abs", 50, "Intermediate", "Pull-Up Bar"),
            item("Ab Wheel Rollout", "Core", "Core", 55, "Advanced", "Ab Wheel"),
            item("Spin Bike", "Cardio", "Legs", 300, "Intermediate", "Bike"),
            item("Air Bike", "Cardio", "Full Body", 320, "Advanced", "Air Bike"),
            item("Ski Erg", "Cardio", "Back, Arms", 260, "Intermediate", "Ski Machine"),
            item("Power Walking", "Cardio", "Full Body", 150, "Beginner", "No"),
            item("Jump Rope Intervals", "HIIT", "Full Body", 360, "Advanced", "Rope"),
            item("Sled Push", "HIIT", "Legs, Core", 280, "Advanced", "Sled"),
            item("Medicine Ball Slams", "HIIT", "Full Body", 180, "Intermediate", "Medicine Ball"),
            item("TRX Row", "Strength", "Back, Arms", 50, "Beginner", "TRX"),
            item("TRX Squat", "Strength", "Legs", 45, "Beginner", "TRX"),
            item("Farmer's Carry", "Strength", "Grip, Core", 80, "Intermediate", "Dumbbells"),
            item("Turkish Get-Up", "Strength", "Full Body", 90, "Advanced", "Kettlebell"),
            item("Sun Salutation", "Flexibility", "Full Body", 90, "Beginner", "Mat"),
            item("Foam Rolling", "Recovery", "Full Body", 40, "Beginner", "Foam Roller")
        );
    }

    private WorkoutCatalogItem item(String name, String category, String target, int calories,
                                    String difficulty, String equipment) {
        return new WorkoutCatalogItem(name, category, target, calories, difficulty, equipment, null, null, 30,
                category + " training movement.");
    }

    private WorkoutCatalogResponse toResponse(WorkoutCatalogItem item) {
        return new WorkoutCatalogResponse(
                item.getWorkoutName(),
                item.getCategory(),
                item.getMainMuscleTarget(),
                item.getEstimatedCaloriesBurned(),
                item.getDifficulty(),
                item.getEquipmentNeeded(),
                item.getDefaultSets(),
                item.getDefaultReps(),
                item.getDurationMinutes(),
                item.getDescription()
        );
    }
}
