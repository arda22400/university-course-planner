package planner.model;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SET;
import edu.princeton.cs.algs4.SeparateChainingHashST;

import java.util.ArrayList;
import java.util.List;

/**
 * Editable set of courses and prerequisites.
 *
 * algs4 Digraph has a fixed number of vertices and no way to remove an edge. The curriculum is
 * therefore kept in symbol tables, and toDigraph() builds a fresh Digraph in O(V + E) when an
 * algorithm needs one.
 *
 * Edge direction: A -> B means "A must be completed before B".
 */
public class Curriculum {
    /** vertex number -> course code */
    private final List<String> codes = new ArrayList<>();
    /** course code -> vertex number (the inverse of codes) */
    private SeparateChainingHashST<String, Integer> index = new SeparateChainingHashST<>();
    private final SeparateChainingHashST<String, Course> courses = new SeparateChainingHashST<>();
    /** course code -> codes of its direct prerequisites */
    private final SeparateChainingHashST<String, SET<String>> prerequisites = new SeparateChainingHashST<>();
    private int prerequisiteCount = 0;

    public int courseCount()       { return codes.size(); }
    public int prerequisiteCount() { return prerequisiteCount; }

    public boolean contains(String code) { return index.contains(Course.normalize(code)); }

    public void addCourse(Course c) {
        if (index.contains(c.code())) throw new IllegalArgumentException("Course already exists: " + c.code());
        index.put(c.code(), codes.size());
        codes.add(c.code());
        courses.put(c.code(), c);
        prerequisites.put(c.code(), new SET<>());
    }

    /** Removes a course and every prerequisite relationship it takes part in. */
    public void removeCourse(String rawCode) {
        String code = require(rawCode);
        prerequisiteCount -= prerequisites.get(code).size();
        prerequisites.delete(code);
        courses.delete(code);
        codes.remove(code);
        for (String other : codes) {
            SET<String> set = prerequisites.get(other);
            if (set.contains(code)) {
                set.delete(code);
                prerequisiteCount--;
            }
        }
        // Vertex numbers after the removed course have shifted, so renumber.
        index = new SeparateChainingHashST<>();
        for (int v = 0; v < codes.size(); v++) index.put(codes.get(v), v);
    }

    /** Cycles are allowed here on purpose: detecting them is a feature of the application. */
    public void addPrerequisite(String rawBefore, String rawAfter) {
        String before = require(rawBefore), after = require(rawAfter);
        if (before.equals(after)) throw new IllegalArgumentException("A course cannot be its own prerequisite: " + before);
        SET<String> set = prerequisites.get(after);
        if (set.contains(before))
            throw new IllegalArgumentException(before + " is already a prerequisite of " + after);
        set.add(before);
        prerequisiteCount++;
    }

    public void removePrerequisite(String rawBefore, String rawAfter) {
        String before = require(rawBefore), after = require(rawAfter);
        SET<String> set = prerequisites.get(after);
        if (!set.contains(before))
            throw new IllegalArgumentException(before + " is not a prerequisite of " + after);
        set.delete(before);
        prerequisiteCount--;
    }

    public Course course(String code)       { return courses.get(require(code)); }
    public String codeOf(int vertex)        { return codes.get(vertex); }
    public int vertexOf(String code)        { return index.get(require(code)); }

    /** Direct prerequisites in alphabetical order. */
    public List<String> prerequisitesOf(String code) {
        List<String> result = new ArrayList<>();
        for (String p : prerequisites.get(require(code))) result.add(p);
        return result;
    }

    public List<Course> allCourses() {
        List<Course> result = new ArrayList<>();
        for (String code : codes) result.add(courses.get(code));
        return result;
    }

    /** Courses not completed yet whose direct prerequisites are all completed. O((V + E) log V): SET is a balanced tree. */
    public List<Course> eligibleCourses(Iterable<String> completedCodes) {
        SET<String> completed = new SET<>();
        for (String c : completedCodes) completed.add(require(c));
        List<Course> result = new ArrayList<>();
        for (String code : codes) {
            if (completed.contains(code)) continue;
            boolean ready = true;
            for (String p : prerequisites.get(code)) {
                if (!completed.contains(p)) { ready = false; break; }
            }
            if (ready) result.add(courses.get(code));
        }
        return result;
    }

    public Digraph toDigraph() {
        Digraph g = new Digraph(codes.size());
        for (int w = 0; w < codes.size(); w++)
            for (String p : prerequisites.get(codes.get(w))) g.addEdge(index.get(p), w);
        return g;
    }

    private String require(String rawCode) {
        String code = Course.normalize(rawCode);
        if (!index.contains(code)) throw new IllegalArgumentException("Unknown course: " + code);
        return code;
    }
}
