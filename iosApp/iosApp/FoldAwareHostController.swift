// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

import UIKit
import ComposeApp

/// Envuelve el controlador de Compose para seguir la bisagra del iPhone Duo.
///
/// El pliegue llega como región reservada `.division` (en coordenadas de esta vista,
/// con sus márgenes) y sólo está activa cuando el dispositivo está a medio abrir; el
/// estado de la bisagra lo da `UIHingeInteraction`. Ambos se publican en
/// `IosHingeHost`, que Compose lee como en Android lee la de Jetpack WindowManager.
///
/// No hay aviso de cambio de regiones: se vuelven a leer en cada layout (girar,
/// abrir/cerrar, Split View) y en cada cambio de la bisagra.
final class FoldAwareHostController: UIViewController {

    private let content: UIViewController
    private var hingeStatus: Int = 0

    init(content: UIViewController) {
        self.content = content
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        addChild(content)
        // El tamaño de Compose lo fija layoutContent(), no el autoresizing.
        content.view.autoresizingMask = []
        view.addSubview(content.view)
        layoutContent()
        content.didMove(toParent: self)

        // The hinge APIs ship with the iOS 27 SDK (Swift 6.4). Older toolchains,
        // such as the CI runners, build the app without iPhone Duo support.
        #if compiler(>=6.4)
        if #available(iOS 27.1, *) {
            let interaction = UIHingeInteraction { [weak self] _, update in
                let status = update.hinge?.status.rawValue ?? 0
                // Compose y UIKit sólo se tocan desde el hilo principal.
                DispatchQueue.main.async {
                    guard let self else { return }
                    self.hingeStatus = status
                    self.publishFold()
                }
            }
            view.addInteraction(interaction)
        }
        #endif
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        // Con el tamaño de transición tampoco se publica el pliegue: sus coordenadas
        // serían las de ese tamaño, no las de Compose.
        if layoutContent() {
            publishFold()
        }
    }

    /// Lado máximo, en píxeles, de la textura que Compose pide a Metal para pintar.
    /// 8192 es el límite del simulador y de las GPU más antiguas (16384 en el resto),
    /// y ninguna pantalla real lo supera.
    private static let maxDrawablePixels: CGFloat = 8192

    /// Al plegar o desplegar el iPhone Duo, UIKit hace un snapshot de la escena con un
    /// tamaño de transición (vacío, o el de la pantalla en píxeles tomado como puntos).
    /// Compose crearía con él una textura de Metal inválida y Metal aborta la app, así
    /// que en ese caso Compose se queda con el último tamaño válido.
    @discardableResult
    private func layoutContent() -> Bool {
        let bounds = view.bounds
        let scale = view.window?.screen.scale ?? traitCollection.displayScale
        let longestSide = max(bounds.width, bounds.height) * max(scale, 1)
        guard bounds.width >= 1, bounds.height >= 1, longestSide <= Self.maxDrawablePixels else { return false }
        if content.view.frame != bounds {
            content.view.frame = bounds
        }
        return true
    }

    // Compose decide la barra de estado y el indicador de inicio.
    override var childForStatusBarStyle: UIViewController? { content }
    override var childForStatusBarHidden: UIViewController? { content }
    override var childForHomeIndicatorAutoHidden: UIViewController? { content }
    override var childForScreenEdgesDeferringSystemGestures: UIViewController? { content }

    private func publishFold() {
        #if compiler(>=6.4)
        guard #available(iOS 27.1, *) else { return }
        let fold = view.reservedRegions(kind: .division, options: .includeInactive).first
        guard let fold, hingeStatus != UIHinge.Status.closed.rawValue else {
            IosHingeHost.shared.clear()
            return
        }
        let frame = fold.frame
        IosHingeHost.shared.update(
            left: frame.minX,
            top: frame.minY,
            right: frame.maxX,
            bottom: frame.maxY,
            isVertical: frame.height > frame.width,
            isSeparating: fold.isActive,
            isHalfOpened: hingeStatus == UIHinge.Status.partiallyOpen.rawValue
        )
        #endif
    }
}
