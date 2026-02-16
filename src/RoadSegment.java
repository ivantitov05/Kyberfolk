import java.util.*;
import java.util.List;

class RoadSegment {
    int startX, startY;
    int endX, endY;
    RoadType type; // MAIN_HIGHWAY, SIDE_ROAD, COASTAL_ROAD
    double importance; // 1.0 - главная, 0.7 - второстепенная и т.д.
    public RoadSegment(int startX, int startY, int endX, int endY, RoadType type, double importance) {
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
            this.type = type;
            this.importance = importance;
    }
}
