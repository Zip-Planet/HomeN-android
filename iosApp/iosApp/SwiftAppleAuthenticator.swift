import Foundation
import AuthenticationServices
import ComposeApp

class SwiftAppleAuthenticator: NSObject, SocialAuthenticator {
    private var continuation: CheckedContinuation<SocialAuthResult, Never>?

    func authenticate() async throws -> SocialAuthResult {
        return await withCheckedContinuation { continuation in
            self.continuation = continuation
            
            let appleIDProvider = ASAuthorizationAppleIDProvider()
            let request = appleIDProvider.createRequest()
            request.requestedScopes = [.fullName, .email]
            
            let authorizationController = ASAuthorizationController(authorizationRequests: [request])
            authorizationController.delegate = self
            authorizationController.presentationContextProvider = self
            authorizationController.performRequests()
        }
    }
}

// 애플 로그인 결과 콜백 처리
extension SwiftAppleAuthenticator: ASAuthorizationControllerDelegate {
    func authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization authorization: ASAuthorization) {
        if let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential {
            if let authorizationCode = appleIDCredential.authorizationCode,
               let codeString = String(data: authorizationCode, encoding: .utf8) {
                
                let idTokenString: String? = {
                    if let identityToken = appleIDCredential.identityToken {
                        return String(data: identityToken, encoding: .utf8)
                    }
                    return nil
                }()
                
                let user = AppleUser(code: codeString, idToken: idTokenString)
                continuation?.resume(returning: SocialAuthResultSuccess(data: user))
            } else {
                continuation?.resume(returning: SocialAuthResultError())
            }
        }
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        continuation?.resume(returning: SocialAuthResultError())
    }
}

// 로그인 창을 띄울 윈도우 설정
extension SwiftAppleAuthenticator: ASAuthorizationControllerPresentationContextProviding {
    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene
        return scene?.windows.first { $0.isKeyWindow } ?? UIWindow()
    }
}
