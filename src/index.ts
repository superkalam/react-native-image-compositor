import { requireNativeModule } from 'expo-modules-core';

import {
  CompositeOptions,
  CompositeResult,
  ImageAlignment,
  ScaleMode,
} from './ImageCompositor.types';

// Export types
export { CompositeOptions, CompositeResult, ImageAlignment, ScaleMode };
export type { Padding } from './ImageCompositor.types';

// Load the native module
const ImageCompositorModule = requireNativeModule('ImageCompositor');

/**
 * Composites a source image onto a background canvas with specified dimensions and styling.
 *
 * This function provides high-performance native image compositing with flexible options for:
 * - Custom canvas dimensions
 * - Background colors
 * - Padding (absolute or percentage-based)
 * - Scaling modes (contain, cover, fill, none)
 * - Image alignment
 * - Output quality and format
 *
 * @param sourceUri - URI of the source image (file:// or content://)
 * @param options - Composition options
 * @returns Promise resolving to the composited image details
 *
 * @example
 * ```typescript
 * // Create A4-sized image with white background and 8% padding
 * const result = await compositeImage('file:///path/to/image.jpg', {
 *   canvasWidth: 794,
 *   canvasHeight: 1123,
 *   backgroundColor: '#FFFFFF',
 *   padding: 0.08,
 *   paddingAsPercentage: true,
 *   scaleMode: ScaleMode.CONTAIN,
 *   alignment: ImageAlignment.CENTER,
 *   quality: 0.95,
 * });
 * console.log('Composited image:', result.uri);
 * ```
 *
 * @example
 * ```typescript
 * // Create thumbnail with custom padding on each side
 * const result = await compositeImage('file:///path/to/image.jpg', {
 *   canvasWidth: 200,
 *   canvasHeight: 200,
 *   backgroundColor: '#F0F0F0',
 *   padding: {
 *     top: 10,
 *     right: 10,
 *     bottom: 10,
 *     left: 10,
 *   },
 *   scaleMode: ScaleMode.COVER,
 * });
 * ```
 */
export async function compositeImage(
  sourceUri: string,
  options: CompositeOptions
): Promise<CompositeResult> {
  // Validate required parameters
  if (!sourceUri || typeof sourceUri !== 'string') {
    throw new Error('sourceUri must be a non-empty string');
  }

  if (!options.canvasWidth || options.canvasWidth <= 0) {
    throw new Error('canvasWidth must be a positive number');
  }

  if (!options.canvasHeight || options.canvasHeight <= 0) {
    throw new Error('canvasHeight must be a positive number');
  }

  // Set defaults
  const compositeOptions = {
    backgroundColor: '#FFFFFF',
    padding: 0,
    paddingAsPercentage: false,
    scaleMode: ScaleMode.CONTAIN,
    alignment: ImageAlignment.CENTER,
    quality: 0.95,
    format: 'jpeg',
    ...options,
  };

  // Call native module
  return ImageCompositorModule.compositeImage(sourceUri, compositeOptions);
}
