// Fabric component view for <M3EShapeClipView>: an RN container masked to an M3E shape.
#import <React/RCTViewComponentView.h>
#import <UIKit/UIKit.h>

#import <react/renderer/components/RNM3ESpec/ComponentDescriptors.h>
#import <react/renderer/components/RNM3ESpec/Props.h>
#import <react/renderer/components/RNM3ESpec/RCTComponentViewHelpers.h>

#if __has_include(<ReactNativeM3EKit/ReactNativeM3EKit-Swift.h>)
#import <ReactNativeM3EKit/ReactNativeM3EKit-Swift.h>
#else
#import "ReactNativeM3EKit-Swift.h"
#endif

using namespace facebook::react;

// Declared in RCTViewComponentView.mm; recomputes borders and resets `layer.mask`.
@interface RCTViewComponentView (M3EInvalidateLayer)
- (void)invalidateLayer;
@end

@interface M3EShapeClipComponentView : RCTViewComponentView
@end

@implementation M3EShapeClipComponentView {
  M3EShapeClipper *_clipper;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
  return concreteComponentDescriptorProvider<M3EShapeClipViewComponentDescriptor>();
}

+ (BOOL)shouldBeRecycled
{
  return NO;
}

- (instancetype)initWithFrame:(CGRect)frame
{
  if (self = [super initWithFrame:frame]) {
    static const auto defaultProps = std::make_shared<const M3EShapeClipViewProps>();
    _props = defaultProps;
    _clipper = [[M3EShapeClipper alloc] initWithView:self];
  }
  return self;
}

- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps
{
  const auto &p = *std::static_pointer_cast<M3EShapeClipViewProps const>(props);
  [super updateProps:props oldProps:oldProps];
  [_clipper updateWithShape:[NSString stringWithUTF8String:p.shape.c_str()] rotation:p.shapeRotation];
}

- (void)invalidateLayer
{
  [super invalidateLayer];
  [_clipper reapplyMask];
}

- (void)layoutSubviews
{
  [super layoutSubviews];
  [_clipper layout];
}

@end

Class<RCTComponentViewProtocol> M3EShapeClipViewCls(void)
{
  return M3EShapeClipComponentView.class;
}
