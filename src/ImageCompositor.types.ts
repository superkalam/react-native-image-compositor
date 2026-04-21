/**
 * Result of image composition operation
 */
export type CompositeResult = {
  /**
   * URI to the composited image file
   */
  uri: string;
  /**
   * Width of the output image in pixels
   */
  width: number;
  /**
   * Height of the output image in pixels
   */
  height: number;
};

/**
 * Position alignment options for the source image
 */
export enum ImageAlignment {
  /**
   * Align to top-left corner
   */
  TOP_LEFT = 'topLeft',
  /**
   * Align to top-center
   */
  TOP_CENTER = 'topCenter',
  /**
   * Align to top-right corner
   */
  TOP_RIGHT = 'topRight',
  /**
   * Align to center-left
   */
  CENTER_LEFT = 'centerLeft',
  /**
   * Align to center (default)
   */
  CENTER = 'center',
  /**
   * Align to center-right
   */
  CENTER_RIGHT = 'centerRight',
  /**
   * Align to bottom-left corner
   */
  BOTTOM_LEFT = 'bottomLeft',
  /**
   * Align to bottom-center
   */
  BOTTOM_CENTER = 'bottomCenter',
  /**
   * Align to bottom-right corner
   */
  BOTTOM_RIGHT = 'bottomRight',
}

/**
 * How the source image should fit within the canvas
 */
export enum ScaleMode {
  /**
   * Scale to fit within canvas, maintaining aspect ratio (default)
   */
  CONTAIN = 'contain',
  /**
   * Scale to fill entire canvas, maintaining aspect ratio (may crop)
   */
  COVER = 'cover',
  /**
   * Stretch to fill canvas (may distort aspect ratio)
   */
  FILL = 'fill',
  /**
   * No scaling, use original size
   */
  NONE = 'none',
}

/**
 * Padding configuration
 */
export type Padding = {
  /**
   * Top padding in pixels or percentage (0.0-1.0)
   */
  top?: number;
  /**
   * Right padding in pixels or percentage (0.0-1.0)
   */
  right?: number;
  /**
   * Bottom padding in pixels or percentage (0.0-1.0)
   */
  bottom?: number;
  /**
   * Left padding in pixels or percentage (0.0-1.0)
   */
  left?: number;
};

/**
 * Options for compositing an image onto a background
 */
export type CompositeOptions = {
  /**
   * Width of the output canvas in pixels
   */
  canvasWidth: number;
  /**
   * Height of the output canvas in pixels
   */
  canvasHeight: number;
  /**
   * Background color in hex format (e.g., '#FFFFFF' for white)
   * @default '#FFFFFF'
   */
  backgroundColor?: string;
  /**
   * Padding around the image. Can be:
   * - Single number: applies to all sides (pixels or percentage)
   * - Object with top/right/bottom/left properties
   * @default 0
   */
  padding?: number | Padding;
  /**
   * Whether padding values are percentages (0.0-1.0) or absolute pixels
   * @default false (pixels)
   */
  paddingAsPercentage?: boolean;
  /**
   * How the source image should be scaled to fit
   * @default ScaleMode.CONTAIN
   */
  scaleMode?: ScaleMode;
  /**
   * Where to align the image within the canvas
   * @default ImageAlignment.CENTER
   */
  alignment?: ImageAlignment;
  /**
   * JPEG compression quality (0.0 - 1.0)
   * @default 0.95
   */
  quality?: number;
  /**
   * Output format
   * @default 'jpeg'
   */
  format?: 'jpeg' | 'png';
};
