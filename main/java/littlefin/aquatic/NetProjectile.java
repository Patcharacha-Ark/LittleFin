package littlefin.aquatic;

public final class NetProjectile {
   public static final double SPEED = 850.0;
   public static final double RANGE = 650.0;
   public double x;
   public double y;
   public double previousX;
   public double previousY;
   public double remaining = 650.0;
   public final double dx;
   public final double dy;

   public NetProjectile(double x, double y, int direction) {
      this.x = x;
      this.y = y;
      this.previousX = x;
      this.previousY = y;
      double a = direction * Math.PI / 4.0;
      this.dx = Math.cos(a);
      this.dy = Math.sin(a);
   }

   public void update(double dt) {
      this.previousX = this.x;
      this.previousY = this.y;
      double step = Math.min(this.remaining, 850.0 * dt);
      this.x = this.x + this.dx * step;
      this.y = this.y + this.dy * step;
      this.remaining -= step;
   }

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
