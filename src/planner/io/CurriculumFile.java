package planner.io;

import planner.model.Course;
import planner.model.Curriculum;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the text format:
 *   COURSE;code;name;credits
 *   PREREQ;before;after
 * Empty lines and lines starting with # are ignored.
 */
public final class CurriculumFile {
    private CurriculumFile() { }

    public static Curriculum load(Path file) throws IOException {
        Curriculum curriculum = new Curriculum();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        // Two passes, so a PREREQ line may appear before the courses it mentions.
        for (String type : new String[] {"COURSE", "PREREQ"}) {
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] f = line.split(";", -1);
                try {
                    if (!f[0].equals("COURSE") && !f[0].equals("PREREQ"))
                        throw new IllegalArgumentException("line must start with COURSE or PREREQ");
                    if (!f[0].equals(type)) continue;
                    if (type.equals("COURSE")) {
                        if (f.length != 4) throw new IllegalArgumentException("expected COURSE;code;name;credits");
                        curriculum.addCourse(new Course(f[1], f[2], Integer.parseInt(f[3].trim())));
                    } else {
                        if (f.length != 3) throw new IllegalArgumentException("expected PREREQ;before;after");
                        curriculum.addPrerequisite(f[1], f[2]);
                    }
                } catch (NumberFormatException e) {
                    throw new IOException(file + ", line " + (i + 1) + ": credits must be a whole number", e);
                } catch (IllegalArgumentException e) {
                    throw new IOException(file + ", line " + (i + 1) + ": " + e.getMessage(), e);
                }
            }
        }
        return curriculum;
    }

    public static void save(Curriculum c, Path file) throws IOException {
        List<String> out = new ArrayList<>();
        for (Course k : c.allCourses()) out.add("COURSE;" + k.code() + ";" + k.name() + ";" + k.credits());
        for (Course k : c.allCourses())
            for (String p : c.prerequisitesOf(k.code())) out.add("PREREQ;" + p + ";" + k.code());
        Files.write(file, out, StandardCharsets.UTF_8);
    }
}
