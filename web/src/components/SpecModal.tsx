import { useEffect, useState } from 'react'

interface SpecModalProps {
  open: boolean
  spec: string
  loading: boolean
  error: string | null
  onSpecChange: (spec: string) => void
  onParse: () => void
  onClose: () => void
}

function SpecModal({
  open,
  spec,
  loading,
  error,
  onSpecChange,
  onParse,
  onClose,
}: SpecModalProps) {
  const [visible, setVisible] = useState(open)
  const [isOpen, setIsOpen] = useState(false)

  /*
   * Opening:
   * 1. Mount modal
   * 2. Start at scale(0.85)
   * 3. Animate to scale(1)
   *
   * Closing:
   * 1. Remove is-open
   * 2. Animate back to scale(0.85)
   * 3. Unmount after 250ms
   */
  useEffect(() => {
    if (open) {
      setVisible(true)

      const frame = window.requestAnimationFrame(() => {
        setIsOpen(true)
      })

      return () => {
        window.cancelAnimationFrame(frame)
      }
    }

    if (visible) {
      setIsOpen(false)

      const timer = window.setTimeout(() => {
        setVisible(false)
      }, 250)

      return () => {
        window.clearTimeout(timer)
      }
    }
  }, [open, visible])

  /*
   * Escape key closes the modal.
   */
  useEffect(() => {
    if (!visible) {
      return
    }

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape' && !loading) {
        onClose()
      }
    }

    window.addEventListener('keydown', handleKeyDown)

    return () => {
      window.removeEventListener(
        'keydown',
        handleKeyDown
      )
    }
  }, [visible, loading, onClose])

  /*
   * Prevent the page behind the modal
   * from scrolling while the modal is open.
   */
  useEffect(() => {
    if (!visible) {
      return
    }

    const previousOverflow =
      document.body.style.overflow

    document.body.style.overflow = 'hidden'

    return () => {
      document.body.style.overflow =
        previousOverflow
    }
  }, [visible])

  if (!visible) {
    return null
  }

  return (
    <div
      className="spec-modal-overlay"
      onMouseDown={(event) => {
        if (
          event.target === event.currentTarget &&
          !loading
        ) {
          onClose()
        }
      }}
    >
      <div
        className={`mac-window ${
          isOpen ? 'is-open' : ''
        }`}
        role="dialog"
        aria-modal="true"
        aria-labelledby="spec-modal-title"
      >

        {/* macOS-style title bar */}
        <div className="mac-titlebar">

          <div className="mac-titlebar">
            <span
              id="spec-modal-title"
              className="mac-title"
            >
              Add OpenAPI Specification
            </span>
          </div>

          <span
            id="spec-modal-title"
            className="mac-title"
          >
            Add OpenAPI Specification
          </span>

        </div>

        {/* Window content */}
        <div className="mac-window-content">

          <div className="modal-description">
            <h3>
              Paste your specification
            </h3>

            <p>
              Add an OpenAPI YAML or JSON
              specification to explore its
              endpoints, parameters, responses
              and schemas.
            </p>
          </div>

          <textarea
            className="spec-editor"
            value={spec}
            onChange={(event) =>
              onSpecChange(event.target.value)
            }
            spellCheck={false}
            placeholder={`openapi: 3.0.3

info:
  title: My API
  version: 1.0.0

paths:
  ...`}
          />

          {/* Parser error */}
          {error && (
            <div className="spec-modal-error">
              {error}
            </div>
          )}

          {/* Actions */}
          <div className="spec-modal-actions">

            <button
              className="modal-cancel-button"
              type="button"
              onClick={onClose}
              disabled={loading}
            >
              Cancel
            </button>

            <button
              className="add-spec-button"
              type="button"
              onClick={onParse}
              disabled={
                loading || !spec.trim()
              }
            >
              {loading
                ? 'Parsing...'
                : 'Parse API'}
            </button>

          </div>

        </div>

      </div>
    </div>
  )
}

export default SpecModal