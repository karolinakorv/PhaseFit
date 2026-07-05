package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;

public class Localizer {
    public static String get(Context context, String key) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        String lang = prefs.getString("app_language", "de");
        boolean isEn = lang.toLowerCase().startsWith("en");

        switch (key) {
            // Zyklusphasen
            case "Menstruation": return isEn ? "Menstruation" : "Menstruation";
            case "Follikelphase": return isEn ? "Follicular Phase" : "Follikelphase";
            case "Ovulation": return isEn ? "Ovulation" : "Ovulation";
            case "Lutealphase": return isEn ? "Luteal Phase" : "Lutealphase";
            case "Unbekannt": return isEn ? "Unknown" : "Unbekannt";
            
            // Moods
            case "Glücklich": return isEn ? "Happy" : "Glücklich";
            case "Traurig": return isEn ? "Sad" : "Traurig";
            case "Müde": return isEn ? "Tired" : "Müde";
            case "Wütend": return isEn ? "Angry" : "Wütend";
            case "Neutral": return isEn ? "Neutral" : "Neutral";
            case "Ängstlich": return isEn ? "Anxious" : "Ängstlich";
            case "Gereizt": return isEn ? "Irritated" : "Gereizt";
            case "Weinend": return isEn ? "Crying" : "Weinend";
            
            // Symptoms
            case "Abgeschlagenheit": return isEn ? "Fatigue" : "Abgeschlagenheit";
            case "Akne": return isEn ? "Acne" : "Akne";
            case "Angstgefühle": return isEn ? "Anxiety" : "Angstgefühle";
            case "Blähungen": return isEn ? "Bloating" : "Blähungen";
            case "Brustspannen": return isEn ? "Breast Tenderness" : "Brustspannen";
            case "Durchfall": return isEn ? "Diarrhea" : "Durchfall";
            case "Empfindlichkeit": return isEn ? "Sensitivity" : "Empfindlichkeit";
            case "Fressattacken": return isEn ? "Binge Eating" : "Fressattacken";
            case "Gereiztheit": return isEn ? "Irritability" : "Gereiztheit";
            case "Heißhunger": return isEn ? "Food Cravings" : "Heißhunger";
            case "Kopfschmerzen": return isEn ? "Headache" : "Kopfschmerzen";
            case "Konzentrationsmangel": return isEn ? "Lack of Concentration" : "Konzentrationsmangel";
            case "Krämpfe": return isEn ? "Cramps" : "Krämpfe";
            case "Lustlosigkeit": return isEn ? "Loss of Interest" : "Lustlosigkeit";
            case "Müdigkeit": return isEn ? "Tiredness" : "Müdigkeit";
            case "Nervosität": return isEn ? "Nervousness" : "Nervosität";
            case "Rückenschmerzen": return isEn ? "Back Pain" : "Rückenschmerzen";
            case "Schlafstörungen": return isEn ? "Sleep Issues" : "Schlafstörungen";
            case "Stimmungsschwankungen": return isEn ? "Mood Swings" : "Stimmungsschwankungen";
            case "Traurigkeit": return isEn ? "Sadness" : "Traurigkeit";
            case "Übelkeit": return isEn ? "Nausea" : "Übelkeit";
            case "Verstopfung": return isEn ? "Constipation" : "Verstopfung";
            case "Wassereinlagerungen": return isEn ? "Water Retention" : "Wassereinlagerungen";
            case "Schmerzen": return isEn ? "Pain" : "Schmerzen";
            
            // Übungen / Exercises
            case "Yoga-Flows": return isEn ? "Yoga Flows" : "Yoga-Flows";
            case "Stretching-Routinen": return isEn ? "Stretching Routines" : "Stretching-Routinen";
            case "Leichter Unterarmstütz (Plank)": return isEn ? "Light Plank" : "Leichter Unterarmstütz (Plank)";
            case "Bear Crawl": return isEn ? "Bear Crawl" : "Bear Crawl";
            case "Leichtes Schwimmen": return isEn ? "Light Swimming" : "Leichtes Schwimmen";
            case "Gemütliches Spazierengehen": return isEn ? "Leisurely Walk" : "Gemütliches Spazierengehen";
            case "Leichtes Radfahren": return isEn ? "Light Cycling" : "Leichtes Radfahren";
            case "Mobilitätsübungen": return isEn ? "Mobility Exercises" : "Mobilitätsübungen";
            case "Beckenheben": return isEn ? "Glute Bridges" : "Beckenheben";
            case "Wandsitzen": return isEn ? "Wall Sit" : "Wandsitzen";
            case "Leichte Crunches": return isEn ? "Light Crunches" : "Leichte Crunches";
            case "Flottes Gehen / Walking": return isEn ? "Brisk Walking" : "Flottes Gehen / Walking";
            case "Gehen auf Laufband (Steigung)": return isEn ? "Incline Treadmill Walk" : "Gehen auf Laufband (Steigung)";
            case "Step-Ups (niedrige Box)": return isEn ? "Step-Ups (Low Box)" : "Step-Ups (niedrige Box)";
            case "Liegestütze": return isEn ? "Push-Ups" : "Liegestütze";
            case "Dips": return isEn ? "Dips" : "Dips";
            case "Bergsteiger": return isEn ? "Mountain Climbers" : "Bergsteiger";
            case "Seilspringen": return isEn ? "Jump Rope" : "Seilspringen";
            case "Inline-Skaten": return isEn ? "Inline Skating" : "Inline-Skaten";
            case "Latzug": return isEn ? "Lat Pulldown" : "Latzug";
            case "Vorgebeugtes Rudern": return isEn ? "Bent Over Row" : "Vorgebeugtes Rudern";
            case "Bizepscurls": return isEn ? "Bicep Curls" : "Bizepscurls";
            case "Trizepsdrücken": return isEn ? "Tricep Pushdown" : "Trizepsdrücken";
            case "Kniebeugen": return isEn ? "Squats" : "Kniebeugen";
            case "Hampelmann": return isEn ? "Jumping Jacks" : "Hampelmann";
            case "Klappmesser": return isEn ? "V-Ups" : "Klappmesser";
            case "Ausdauerlauf / Joggen": return isEn ? "Cardio Run / Jogging" : "Ausdauerlauf / Joggen";
            case "Radfahren": return isEn ? "Cycling" : "Radfahren";
            case "Tiefe Ausfallschritte": return isEn ? "Deep Lunges" : "Tiefe Ausfallschritte";
            case "Wadenheben": return isEn ? "Calf Raises" : "Wadenheben";
            case "Box-Step-Ups": return isEn ? "Box Step-Ups" : "Box-Step-Ups";
            case "Burpees": return isEn ? "Burpees" : "Burpees";
            case "Diamond Push-Ups": return isEn ? "Diamond Push-Ups" : "Diamond Push-Ups";
            case "Klimmzüge": return isEn ? "Pull-Ups" : "Klimmzüge";
            case "Sprints": return isEn ? "Sprints" : "Sprints";
            case "Intervallläufe": return isEn ? "Interval Runs" : "Intervallläufe";
            case "Schnelles Schwimmen": return isEn ? "Fast Swimming" : "Schnelles Schwimmen";
            case "Schweres Kreuzheben": return isEn ? "Heavy Deadlifts" : "Schweres Kreuzheben";
            case "Schweres Bankdrücken": return isEn ? "Heavy Bench Press" : "Schweres Bankdrücken";
            case "Schulterdrücken": return isEn ? "Overhead Press" : "Schulterdrücken";
            case "Kettlebell-Schwung": return isEn ? "Kettlebell Swings" : "Kettlebell-Schwung";
            case "Russischer Twist (schnell)": return isEn ? "Fast Russian Twists" : "Russischer Twist (schnell)";
            case "Schattenboxen": return isEn ? "Shadow Boxing" : "Schattenboxen";
            case "Fahrrad-Crunches": return isEn ? "Bicycle Crunches" : "Fahrrad-Crunches";
            case "Trailrunning": return isEn ? "Trail Running" : "Trailrunning";
            case "Treppensprints": return isEn ? "Stair Sprints" : "Treppensprints";
            case "Explosive Jump-Squats": return isEn ? "Explosive Jump Squats" : "Explosive Jump-Squats";
            case "Bulgarische Kniebeugen": return isEn ? "Bulgarian Split Squats" : "Bulgarische Kniebeugen";
            case "Seitstütz": return isEn ? "Side Plank" : "Seitstütz";
            case "Rückenstrecker": return isEn ? "Back Extensions" : "Rückenstrecker";
            case "Superman": return isEn ? "Superman" : "Superman";
            case "Moderates Joggen": return isEn ? "Moderate Jogging" : "Moderates Joggen";
            case "Wandern": return isEn ? "Hiking" : "Wandern";
            case "Rudergerät": return isEn ? "Rowing Machine" : "Rudergerät";
            case "Crosstrainer": return isEn ? "Elliptical Trainer" : "Crosstrainer";
            case "Einarmiges Rudern": return isEn ? "One-Arm Row" : "Einarmiges Rudern";
            case "Face Pulls": return isEn ? "Face Pulls" : "Face Pulls";
            case "Seitliche Ausfallschritte": return isEn ? "Side Lunges" : "Seitliche Ausfallschritte";
            case "Sit-Ups": return isEn ? "Sit-Ups" : "Sit-Ups";
            case "Kniehebelauf": return isEn ? "High Knees" : "Kniehebelauf";
            case "Zügiges Walken": return isEn ? "Brisk Walking" : "Zügiges Walken";
            case "Moderates Radfahren": return isEn ? "Moderate Cycling" : "Moderates Radfahren";
            case "Stairmaster": return isEn ? "Stairmaster" : "Stairmaster";
            case "Sumo-Kniebeugen": return isEn ? "Sumo Squats" : "Sumo-Kniebeugen";

            // Exercise Categories (Health Connect)
            case "Laufen": return isEn ? "Running" : "Laufen";
            case "Schwimmen": return isEn ? "Swimming" : "Schwimmen";
            case "Yoga": return isEn ? "Yoga" : "Yoga";
            case "Gehen": return isEn ? "Walking" : "Gehen";
            case "Pilates": return isEn ? "Pilates" : "Pilates";
            case "HIIT": return isEn ? "HIIT" : "HIIT";
            case "Krafttraining": return isEn ? "Strength Training" : "Krafttraining";
            case "Aktivität": return isEn ? "Activity" : "Aktivität";

            // Custom UI keys
            case "Aktuelle Phase": return isEn ? "Current Phase" : "Aktuelle Phase";
            case "Energie": return isEn ? "Energy" : "Energie";
            case "Status": return isEn ? "Status" : "Status";
            case "Empfehlung des Tages": return isEn ? "Recommendation of the Day" : "Empfehlung des Tages";
            case "Bestes Workout für diese Phase:": return isEn ? "Best workout for this phase:" : "Bestes Workout für diese Phase:";
            case "Quick Log": return isEn ? "Quick Log" : "Quick Log";
            case "Periode": return isEn ? "Period" : "Periode";
            case "Symptome": return isEn ? "Symptoms" : "Symptome";
            case "Stimmung": return isEn ? "Mood" : "Stimmung";
            case "Workouts": return isEn ? "Workouts" : "Workouts";
            case "Logge Daten": return isEn ? "Log Data" : "Logge Daten";
            case "Warte auf Input": return isEn ? "Waiting for Input" : "Warte auf Input";
            case "Bitte trage deine letzte Periode ein, damit ich deinen Zyklus berechnen kann!":
                return isEn ? "Please enter your last period so I can calculate your cycle!" : "Bitte trage deine letzte Periode ein, damit ich deinen Zyklus berechnen kann!";
            case "No data":
            case "Keine Daten": return isEn ? "No data" : "Keine Daten";
            case "Tracking": return isEn ? "Tracking" : "Tracking";
            case "Profile":
            case "Profil": return isEn ? "Profile" : "Profil";
            case "Home": return isEn ? "Home" : "Home";
            case "Day %d of 28":
            case "Tag %d von 28": return isEn ? "Day %d of 28" : "Tag %d von 28";

            // Phase Specific Recommendations
            case "Niedrig": return isEn ? "Low" : "Niedrig";
            case "Steigend": return isEn ? "Rising" : "Steigend";
            case "Maximum": return isEn ? "Maximum" : "Maximum";
            case "Abnehmend": return isEn ? "Decreasing" : "Abnehmend";

            case "Sanftes Training": return isEn ? "Gentle Training" : "Sanftes Training";
            case "Action-Ready": return isEn ? "Action-Ready" : "Action-Ready";
            case "High Performance": return isEn ? "High Performance" : "High Performance";
            case "Moderates Training": return isEn ? "Moderate Training" : "Moderates Training";
            case "Regeneration": return isEn ? "Regeneration" : "Regeneration";
            case "Erholung": return isEn ? "Recovery" : "Erholung";
            case "Regeneration (Schlafmangel)": return isEn ? "Regeneration (Sleep Deprived)" : "Regeneration (Schlafmangel)";

            case "Dein Körper reinigt sich. Gönn dir Ruhe oder sanftes Yoga.":
                return isEn ? "Your body is clearing itself. Treat yourself to rest or gentle yoga." : "Dein Körper reinigt sich. Gönn dir Ruhe oder sanftes Yoga.";
            case "Dein Östrogen steigt! Perfekt für Krafttraining.":
                return isEn ? "Your estrogen is rising! Perfect for strength training." : "Dein Östrogen steigt! Perfekt für Krafttraining.";
            case "Du bist am leistungsfähigsten. Zeit für Sprints!":
                return isEn ? "You are at your peak performance. Time for sprints!" : "Du bist am leistungsfähigsten. Zeit für Sprints!";
            case "Hör auf dein Bauchgefühl. Zeit für Pilates.":
                return isEn ? "Listen to your body. Time for pilates." : "Hör auf dein Bauchgefühl. Zeit für Pilates.";

            case "Schmerzlevel %d/10: Heute bitte relaxen. Dein Körper braucht Ruhe. Ein gemütlicher Spaziergang ist okay, aber kein hartes Workout!":
                return isEn ? "Pain level %d/10: Please relax today. Your body needs rest. A leisurely walk is okay, but no hard workout!" : "Schmerzlevel %d/10: Heute bitte relaxen. Dein Körper braucht Ruhe. Ein gemütlicher Spaziergang ist okay, aber kein hartes Workout!";
            case "Du fühlst dich müde. Mach heute nur einen gemütlichen Spaziergang und entspann dich.":
                return isEn ? "You feel tired. Just take a leisurely walk today and relax." : "Du fühlst dich müde. Mach heute nur einen gemütlichen Spaziergang und entspann dich.";
            case "Du hast letzte Nacht nur %.1f Stunden geschlafen. Mache heute ein regeneratives Training (z.B. Stretching oder Gehen).":
                return isEn ? "You only slept %.1f hours last night. Do a regenerative workout today (e.g. stretching or walking)." : "Du hast letzte Nacht nur %.1f Stunden geschlafen. Mache heute ein regeneratives Training (z.B. Stretching oder Gehen).";

            case "Zyklusphase: ": return isEn ? "Cycle Phase: " : "Zyklusphase: ";
            case "Zyklusphase: Unbekannt": return isEn ? "Cycle Phase: Unknown" : "Zyklusphase: Unbekannt";
            case "Profil bearbeiten": return isEn ? "Edit Profile" : "Profil bearbeiten";
            case "Dauer: %d Min. | %.1f kcal | %s": return isEn ? "Duration: %d Min. | %.1f kcal | %s" : "Dauer: %d Min. | %.1f kcal | %s";
            case "Dieses Training wurde von deiner Uhr aufgezeichnet. Details findest du in deiner Fitbit-App.":
                return isEn ? "This workout was logged by your watch. Check your Fitbit app for details." : "Dieses Training wurde von deiner Uhr aufgezeichnet. Details findest du in deiner Fitbit-App.";
            case "Quelle: ": return isEn ? "Source: " : "Quelle: ";
            case "Quelle: Smartwatch": return isEn ? "Source: Smartwatch" : "Quelle: Smartwatch";
            case "Quelle: PhaseFit": return isEn ? "Source: PhaseFit" : "Quelle: PhaseFit";
            case " • Quelle: Smartwatch": return isEn ? " • Source: Smartwatch" : " • Quelle: Smartwatch";
            case " • Quelle: PhaseFit": return isEn ? " • Source: PhaseFit" : " • Quelle: PhaseFit";

            // Workout Activity
            case "Dein Training": return isEn ? "Your Workout" : "Dein Training";
            case "Zyklusphase: Lädt...": return isEn ? "Cycle Phase: Loading..." : "Zyklusphase: Lädt...";
            case "Empfohlenes Training wird geladen...": return isEn ? "Recommended training is loading..." : "Empfohlenes Training wird geladen...";
            case "Freies Training starten": return isEn ? "Start Free Workout" : "Freies Training starten";
            case "Wie möchtest du messen?": return isEn ? "How do you want to track?" : "Wie möchtest du messen?";
            case "Handy": return isEn ? "Phone" : "Handy";
            case "Uhr": return isEn ? "Watch" : "Uhr";
            case "Wo bist du?": return isEn ? "Where are you?" : "Wo bist du?";
            case "Inside": return isEn ? "Indoor" : "Inside";
            case "Outside": return isEn ? "Outdoor" : "Outside";
            case "Gym": return isEn ? "Gym" : "Gym";
            case "Empfehlungen für dich:": return isEn ? "Recommendations for you:" : "Empfehlungen für dich:";
            case "Dein Trainingsverlauf": return isEn ? "Your Workout History" : "Dein Trainingsverlauf";
            case "Noch keine Trainings absolviert.": return isEn ? "No workouts completed yet." : "Noch keine Trainings absolviert.";
            case "Bitte trage deine Periode im Kalender ein, um personalisierte Trainingsempfehlungen zu erhalten.":
                return isEn ? "Please log your period in the calendar to receive personalized training recommendations." : "Bitte trage deine Periode im Kalender ein, um personalisierte Trainingsempfehlungen zu erhalten.";
            case "Wichtiger Hinweis": return isEn ? "Important Notice" : "Wichtiger Hinweis";
            case "Tippe zum Starten": return isEn ? "Tap to start" : "Tippe zum Starten";
            case "Training löschen": return isEn ? "Delete Workout" : "Training löschen";
            case "Möchtest du dieses Training wirklich dauerhaft aus deinem Verlauf löschen?":
                return isEn ? "Do you really want to permanently delete this workout from your history?" : "Möchtest du dieses Training wirklich dauerhaft aus deinem Verlauf löschen?";
            case "Ja, löschen": return isEn ? "Yes, delete" : "Ja, löschen";
            case "Abbrechen": return isEn ? "Cancel" : "Abbrechen";
            case "Training gelöscht": return isEn ? "Workout deleted" : "Training gelöscht";
            case "Vibration bei Wiederholungen": return isEn ? "Vibration on repetitions" : "Vibration bei Wiederholungen";
            case "Dunkelmodus": return isEn ? "Dark Mode" : "Dunkelmodus";

            case "Achtung: Aufgrund deiner Schmerzen (": return isEn ? "Warning: Due to your pain (" : "Achtung: Aufgrund deiner Schmerzen (";
            case "/10) solltest du heute lieber pausieren oder nur ganz sanfte Dehnübungen machen.\n\n":
                return isEn ? "/10) you should take a break today or only do very gentle stretching exercises.\n\n" : "/10) solltest du heute lieber pausieren oder nur ganz sanfte Dehnübungen machen.\n\n";
            case "Hinweis: Du fühlst dich müde. Reduziere die Intensität und mach heute lieber ein leichtes Regenerationstraining.\n\n":
                return isEn ? "Note: You feel tired. Reduce the intensity and do a light recovery workout today instead.\n\n" : "Hinweis: Du fühlst dich müde. Reduziere die Intensität und mach heute lieber ein leichtes Regenerationstraining.\n\n";
            case "In deiner Menstruationsphase ist deine Energie am niedrigsten. Wir empfehlen sanftes Yoga, Stretching oder entspannte Spaziergänge. Vermeide heute schweres Krafttraining.":
                return isEn ? "In your menstrual phase, your energy is at its lowest. We recommend gentle yoga, stretching, or relaxed walks. Avoid heavy weight training today." : "In deiner Menstruationsphase ist deine Energie am niedrigsten. Wir empfehlen sanftes Yoga, Stretching oder entspannte Spaziergänge. Vermeide heute schweres Krafttraining.";
            case "Deine Energie steigt spürbar an! Ein optimaler Zeitpunkt, um Kraft und Ausdauer aufzubauen. Perfekt für Kniebeugen, Ausdauersport oder intensiveres Krafttraining.":
                return isEn ? "Your energy is rising noticeably! An optimal time to build strength and endurance. Perfect for squats, cardio, or more intense weight training." : "Deine Energie steigt spürbar an! Ein optimaler Zeitpunkt, um Kraft und Ausdauer aufzubauen. Perfekt für Kniebeugen, Ausdauersport oder intensiveres Krafttraining.";
            case "Höchstleistung! Dein Östrogenspiegel ist am höchsten. Du hast maximale Kraft und Ausdauer. Der perfekte Tag für schwere Krafteinheiten (z. B. Kreuzheben) oder High-Intensity-Intervalle.":
                return isEn ? "Peak performance! Your estrogen levels are at their highest. You have maximum strength and endurance. The perfect day for heavy weight sessions (e.g., deadlifts) or high-intensity intervals." : "Höchstleistung! Dein Östrogenspiegel ist am höchsten. Du hast maximale Kraft und Ausdauer. Der perfekte Tag für schwere Krafteinheiten (z. B. Kreuzheben) oder High-Intensity-Intervalle.";
            case "Deine Energie nimmt langsam ab. Empfehlenswert sind jetzt moderates Ausdauertraining (z. B. Rudergerät, Crosstrainer) und stabilisierende Kraftübungen (Planks, Core-Training).":
                return isEn ? "Your energy is slowly decreasing. Moderate endurance training (e.g., rowing machine, elliptical) and stabilizing strength exercises (planks, core training) are recommended now." : "Deine Energie nimmt langsam ab. Empfehlenswert sind jetzt moderates Ausdauertraining (z. B. Rudergerät, Crosstrainer) und stabilisierende Kraftübungen (Planks, Core-Training).";

            case "Aufgrund deiner Schmerzen (": return isEn ? "Due to your pain (" : "Aufgrund deiner Schmerzen (";
            case "/10) solltest du heute lieber pausieren oder nur ganz sanfte Bewegungen machen.":
                return isEn ? "/10) you should take a break today or only do very gentle movements." : "/10) solltest du heute lieber pausieren oder nur ganz sanfte Bewegungen machen.";
            case "Du fühlst dich müde. Hör auf deinen Körper und mach heute eher ein Regenerations-Training.":
                return isEn ? "You feel tired. Listen to your body and do a recovery workout today." : "Du fühlst dich müde. Hör auf deinen Körper und mach heute eher ein Regenerations-Training.";

            // Mood Activity
            case "Wie fühlst du dich?": return isEn ? "How do you feel?" : "Wie fühlst du dich?";
            case "Wähle deine Stimmung aus!": return isEn ? "Select your mood!" : "Wähle deine Stimmung aus!";
            case "Stimmung speichern": return isEn ? "Save Mood" : "Stimmung speichern";
            case "Zurück": return isEn ? "Back" : "Zurück";
            case "Bitte wähle eine Stimmung aus!": return isEn ? "Please select a mood!" : "Bitte wähle eine Stimmung aus!";
            case "Stimmung gespeichert! ": return isEn ? "Mood saved! " : "Stimmung gespeichert! ";
            case " Tage": return isEn ? " days" : " Tage";
            case " Jahre": return isEn ? " years" : " Jahre";

            // Activity Levels
            case "Keine Aktivität":
            case "No activity": return isEn ? "No Activity" : "Keine Aktivität";
            case "1-2 mal pro Woche":
            case "1-2 times a week": return isEn ? "1-2 times a week" : "1-2 mal pro Woche";
            case "3-4 mal pro Woche":
            case "3-4 times a week": return isEn ? "3-4 times a week" : "3-4 mal pro Woche";
            case "5-6 mal pro Woche":
            case "5-6 times a week": return isEn ? "5-6 times a week" : "5-6 mal pro Woche";
            case "Täglich":
            case "Daily": return isEn ? "Daily" : "Täglich";

            default: return key;
        }
    }
}
