// Fabric component view for <M3EView>. The SwiftUI side lives in M3EHostController.swift.
#import <React/RCTViewComponentView.h>
#import <UIKit/UIKit.h>

#import <react/renderer/components/RNM3ESpec/ComponentDescriptors.h>
#import <react/renderer/components/RNM3ESpec/EventEmitters.h>
#import <react/renderer/components/RNM3ESpec/Props.h>
#import <react/renderer/components/RNM3ESpec/RCTComponentViewHelpers.h>

#if __has_include(<ReactNativeM3EKit/ReactNativeM3EKit-Swift.h>)
#import <ReactNativeM3EKit/ReactNativeM3EKit-Swift.h>
#else
#import "ReactNativeM3EKit-Swift.h"
#endif

using namespace facebook::react;

@interface M3EViewComponentView : RCTViewComponentView <RCTM3EViewViewProtocol>
@end

@implementation M3EViewComponentView {
  M3EHostController *_host;
  // Size measured before the event emitter was attached; sent once it is.
  BOOL _hasPendingSize;
  double _pendingWidth;
  double _pendingHeight;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
  return concreteComponentDescriptorProvider<M3EViewComponentDescriptor>();
}

// A recycled view could come back as a different component; always build a fresh one.
+ (BOOL)shouldBeRecycled
{
  return NO;
}

- (instancetype)initWithFrame:(CGRect)frame
{
  if (self = [super initWithFrame:frame]) {
    static const auto defaultProps = std::make_shared<const M3EViewProps>();
    _props = defaultProps;
    _host = [[M3EHostController alloc] initWithView:self];
    __weak M3EViewComponentView *weakSelf = self;
    _host.onEvent = ^(NSString *name, NSString *payload) {
      [weakSelf emitEvent:name payload:payload];
    };
    _host.onSize = ^(double width, double height) {
      [weakSelf emitSizeWidth:width height:height];
    };
  }
  return self;
}

- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps
{
  const auto &p = *std::static_pointer_cast<M3EViewProps const>(props);
  [_host updateWithComponent:[NSString stringWithUTF8String:p.component.c_str()]
                       props:[NSString stringWithUTF8String:p.props.c_str()]
                       theme:[NSString stringWithUTF8String:p.theme.c_str()]
                       value:p.value];
  [super updateProps:props oldProps:oldProps];
}

- (void)handleCommand:(const NSString *)commandName args:(const NSArray *)args
{
  RCTM3EViewHandleCommand(self, commandName, args);
}

- (void)dispatch:(NSString *)name args:(NSString *)args
{
  [_host command:name args:args];
}

- (void)layoutSubviews
{
  [super layoutSubviews];
  [_host layout];
}

- (void)emitEvent:(NSString *)name payload:(NSString *)payload
{
  if (!_eventEmitter) {
    return;
  }
  std::static_pointer_cast<M3EViewEventEmitter const>(_eventEmitter)
      ->onM3EEvent(M3EViewEventEmitter::OnM3EEvent{
          .name = std::string(name.UTF8String),
          .payload = std::string(payload.UTF8String),
      });
}

- (void)updateEventEmitter:(EventEmitter::Shared const &)eventEmitter
{
  [super updateEventEmitter:eventEmitter];
  if (_hasPendingSize) {
    _hasPendingSize = NO;
    [self emitSizeWidth:_pendingWidth height:_pendingHeight];
  }
}

- (void)emitSizeWidth:(double)width height:(double)height
{
  if (!_eventEmitter) {
    _hasPendingSize = YES;
    _pendingWidth = width;
    _pendingHeight = height;
    return;
  }
  std::static_pointer_cast<M3EViewEventEmitter const>(_eventEmitter)
      ->onM3ESize(M3EViewEventEmitter::OnM3ESize{.width = width, .height = height});
}

@end

Class<RCTComponentViewProtocol> M3EViewCls(void)
{
  return M3EViewComponentView.class;
}
