package littlefin.aquatic;

/** Tracks a fired net and computes intersections with circular targets. */
public final class NetProjectile {
   /** Constant defining the speed. */
   public static final double SPEED = 850.0;
   /** Constant defining the range. */
   public static final double RANGE = 650.0;
   /** Horizontal position in world or local coordinates. */
   public double x;
   /** Vertical position in world or local coordinates. */
   public double y;
   /** Projectile horizontal position before the last update. */
   public double previousX;
   /** Projectile vertical position before the last update. */
   public double previousY;
   /** Remaining projectile travel distance. */
   public double remaining = RANGE;
   /** Horizontal direction component. */
   public final double dx;
   /** Vertical direction component. */
   public final double dy;

   /**
    * Creates a net projectile with the supplied configuration.
    *
    * @param x horizontal coordinate
    * @param y vertical coordinate
    * @param direction movement or facing direction
    */
   public NetProjectile(double x, double y, int direction) {
      this.x = x;
      this.y = y;
      this.previousX = x;
      this.previousY = y;
      double a = direction * Math.PI / 4.0;
      this.dx = Math.cos(a);
      this.dy = Math.sin(a);
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    */
   public void update(double dt) {
      this.previousX = this.x;
      this.previousY = this.y;
      double step = Math.min(this.remaining, SPEED * dt);
      this.x = this.x + this.dx * step;
      this.y = this.y + this.dy * step;
      this.remaining -= step;
   }

   /**
    * Calculates the intersection parameter along the projectile movement segment.
    *
    * @param tx target horizontal coordinate
    * @param ty target vertical coordinate
    * @param r radius, action or value supplied to the operation
    * @return the first intersection parameter in [0, 1], or positive infinity if no intersection occurs
    */
   public double hitParameter(double tx, double ty, double r) {
      double vx = this.x - this.previousX;
      double vy = this.y - this.previousY;
      double fx = this.previousX - tx;
      double fy = this.previousY - ty;
      double a = vx * vx + vy * vy;
      double c = fx * fx + fy * fy - r * r;
      if (c <= 0.0) {
         return 0.0;
      }

      if (a == 0.0) {
         return Double.POSITIVE_INFINITY;
      }

      double b = 2.0 * (fx * vx + fy * vy);
      double disc = b * b - 4.0 * a * c;
      if (disc < 0.0) {
         return Double.POSITIVE_INFINITY;
      }

      double t = (-b - Math.sqrt(disc)) / (2.0 * a);
      return t >= 0.0 && t <= 1.0 ? t : Double.POSITIVE_INFINITY;
   }
}
